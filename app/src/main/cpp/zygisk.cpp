#include <jni.h>
#include <android/log.h>
#include <fcntl.h>
#include <sys/mman.h>
#include <sys/socket.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <sys/uio.h>
#include <unistd.h>

#include <algorithm>
#include <cerrno>
#include <cstdint>
#include <cstdio>
#include <climits>
#include <cstring>
#include <dlfcn.h>
#include <memory>
#include <mutex>
#include <string>
#include <string_view>
#include <vector>

#include "zygisk.h"
#include "generated/host_paths.h"
#include "third_party/Dobby/include/dobby.h"
#include "third_party/lsplant/include/lsplant.hpp"
#include "third_party/xdl/include/xdl.h"

extern "C" void* xdl_dsym_prefix(void* handle, const char* symbol, size_t* symbol_size);

#define TAG "ModernQQ"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

namespace {

constexpr const char* kPayloadDir = "files/modernqq";
constexpr const char* kPayloadApk = "modernqq.apk";
constexpr const char* kPayloadDexPrefix = "classes";
constexpr const char* kPayloadLsplant = "liblsplant.so";
constexpr size_t kMaxPath = 512;

constexpr uint32_t kRequestCopyPayload = 1;
constexpr uint32_t kRequestReadSettings = 2;
constexpr uint32_t kMaxSettingsBytes = 1024 * 1024;

struct CompanionRequest {
    uint32_t kind;
    uint32_t uid;
    uint32_t gid;
    uint32_t user_id;
    uint32_t path_len;
    char path[kMaxPath];
};

zygisk::Api* g_api = nullptr;

// connectCompanion() is only valid in preAppSpecialize. Preload the module app's
// settings.xml there and keep it for the payload JNI call after specialization.
std::mutex g_settings_mutex;
std::vector<uint8_t> g_cached_settings;
bool g_cached_settings_loaded = false;

bool read_file(const std::string& path, std::vector<uint8_t>& out);

bool send_all(int fd, const void* data, size_t size) {
    const auto* bytes = static_cast<const uint8_t*>(data);
    while (size > 0) {
        ssize_t n = send(fd, bytes, size, MSG_NOSIGNAL);
        if (n < 0 && errno == EINTR) continue;
        if (n <= 0) return false;
        bytes += n;
        size -= static_cast<size_t>(n);
    }
    return true;
}

bool recv_exact(int fd, void* data, size_t size) {
    auto* bytes = static_cast<uint8_t*>(data);
    while (size > 0) {
        ssize_t n = recv(fd, bytes, size, 0);
        if (n < 0 && errno == EINTR) continue;
        if (n <= 0) return false;
        bytes += n;
        size -= static_cast<size_t>(n);
    }
    return true;
}

bool read_module_settings(int user_id, std::vector<uint8_t>& out) {
    if (user_id < 0 || user_id > 99999) return false;
    std::string path = "/data/user/" + std::to_string(user_id) + "/" +
                       modernqq::host_paths::kModulePackage + "/shared_prefs/settings.xml";
    if (!read_file(path, out)) return false;
    if (out.size() > kMaxSettingsBytes) {
        out.clear();
        return false;
    }
    return true;
}

bool starts_with(std::string_view value, std::string_view prefix) {
    return value.size() >= prefix.size() && value.substr(0, prefix.size()) == prefix;
}

bool ends_with(std::string_view value, std::string_view suffix) {
    return value.size() >= suffix.size() && value.substr(value.size() - suffix.size()) == suffix;
}

std::string jstring_to_string(JNIEnv* env, jstring value) {
    if (value == nullptr) return {};
    const char* chars = env->GetStringUTFChars(value, nullptr);
    if (chars == nullptr) return {};
    std::string result(chars);
    env->ReleaseStringUTFChars(value, chars);
    return result;
}

bool all_digits(std::string_view value) {
    if (value.empty()) return false;
    for (char c : value) {
        if (c < '0' || c > '9') return false;
    }
    return true;
}

bool valid_app_data_dir(std::string_view path) {
    if (path.empty() || path.find("..") != std::string_view::npos ||
        path.find("//") != std::string_view::npos) {
        return false;
    }
    const std::string_view package = modernqq::host_paths::kPackage;
    if (starts_with(path, "/data/data/")) {
        return path == "/data/data/" + std::string(package);
    }
    const std::string_view userPrefix = "/data/user/";
    if (!starts_with(path, userPrefix)) return false;
    auto rest = path.substr(userPrefix.size());
    auto slash = rest.find('/');
    if (slash == std::string_view::npos) return false;
    if (!all_digits(rest.substr(0, slash))) return false;
    return rest.substr(slash + 1) == package;
}

bool valid_module_fd(int dirfd) {
    char linkPath[64];
    snprintf(linkPath, sizeof(linkPath), "/proc/self/fd/%d", dirfd);
    char resolved[PATH_MAX];
    ssize_t len = readlink(linkPath, resolved, sizeof(resolved) - 1);
    if (len <= 0) return false;
    resolved[len] = '\0';
    std::string_view path(resolved);
    if (path.find("..") != std::string_view::npos) return false;
    return starts_with(path, "/data/adb/modules/") || starts_with(path, "/data/adb/modules_update/");
}

bool copy_file_at(int source_dir_fd, const char* source_name, const std::string& dest_dir,
                  uid_t uid, gid_t gid, mode_t mode) {
    int in = openat(source_dir_fd, source_name, O_RDONLY | O_CLOEXEC);
    if (in < 0) {
        LOGE("companion open source %s failed: %s", source_name, strerror(errno));
        return false;
    }
    const char* base = strrchr(source_name, '/');
    std::string final_path = dest_dir + "/" + (base ? base + 1 : source_name);
    std::string temp_path = final_path + ".tmp." + std::to_string(getpid());
    int out = open(temp_path.c_str(), O_WRONLY | O_CREAT | O_TRUNC | O_CLOEXEC, mode);
    if (out < 0) {
        LOGE("companion open dest %s failed: %s", temp_path.c_str(), strerror(errno));
        close(in);
        return false;
    }
    bool ok = fchown(out, uid, gid) == 0 && fchmod(out, mode) == 0;
    char buffer[64 * 1024];
    while (ok) {
        ssize_t read_size = read(in, buffer, sizeof(buffer));
        if (read_size == 0) break;
        if (read_size < 0) {
            if (errno == EINTR) continue;
            ok = false;
            break;
        }
        ssize_t offset = 0;
        while (offset < read_size) {
            ssize_t written = write(out, buffer + offset, static_cast<size_t>(read_size - offset));
            if (written <= 0) {
                if (written < 0 && errno == EINTR) continue;
                ok = false;
                break;
            }
            offset += written;
        }
    }
    close(in);
    if (close(out) != 0) ok = false;
    if (ok && rename(temp_path.c_str(), final_path.c_str()) != 0) {
        LOGE("companion rename %s failed: %s", final_path.c_str(), strerror(errno));
        ok = false;
    }
    if (!ok) unlink(temp_path.c_str());
    return ok;
}

void companion_entry(int client_fd) {
    CompanionRequest request{};
    if (!recv_exact(client_fd, &request, sizeof(request))) {
        LOGW("companion bad request");
        close(client_fd);
        return;
    }
    if (request.kind == kRequestReadSettings) {
        std::vector<uint8_t> data;
        const bool ok = read_module_settings(static_cast<int>(request.user_id), data);
        const uint32_t length = ok ? static_cast<uint32_t>(data.size()) : 0;
        bool sent = send_all(client_fd, &length, sizeof(length));
        if (sent && length > 0) sent = send_all(client_fd, data.data(), data.size());
        close(client_fd);
        LOGI("companion read settings %s bytes=%u user=%d", ok ? "ok" : "missing", length,
             static_cast<int>(request.user_id));
        return;
    }
    if (request.kind != kRequestCopyPayload) {
        LOGW("companion unknown request kind=%u", request.kind);
        close(client_fd);
        return;
    }
    // The companion runs as root, so it can open the module directory directly.
    // The app process cannot read /data/adb; getModuleDir() is unavailable on some
    // Zygisk implementations (observed returning -1 on Zygisk Next 1.5.0).
    int source_dir_fd = open("/data/adb/modules/modernqq_zygisk",
                             O_RDONLY | O_DIRECTORY | O_CLOEXEC);
    bool ok = false;
    if (source_dir_fd >= 0 && request.path_len < sizeof(request.path)) {
        request.path[sizeof(request.path) - 1] = '\0';
        std::string dest_root(request.path, request.path_len);
        if (valid_app_data_dir(dest_root) && valid_module_fd(source_dir_fd)) {
            std::string dest_dir = dest_root + "/" + kPayloadDir;
            std::string files_dir = dest_root + "/files";
            struct stat st{};
            if (lstat(files_dir.c_str(), &st) != 0) {
                if (mkdir(files_dir.c_str(), 0751) == 0) {
                    chown(files_dir.c_str(), request.uid, request.gid);
                }
            }
            if (lstat(dest_dir.c_str(), &st) != 0) {
                if (mkdir(dest_dir.c_str(), 0700) != 0) {
                    LOGE("companion mkdir %s failed: %s", dest_dir.c_str(), strerror(errno));
                }
            }
            if (lstat(dest_dir.c_str(), &st) == 0 && S_ISDIR(st.st_mode)) {
                chown(dest_dir.c_str(), request.uid, request.gid);
                chmod(dest_dir.c_str(), 0700);
                ok = copy_file_at(source_dir_fd, "payload/classes.dex", dest_dir, request.uid,
                                  request.gid, 0600) &&
                     copy_file_at(source_dir_fd, "payload/modernqq.apk", dest_dir, request.uid,
                                  request.gid, 0600) &&
                     copy_file_at(source_dir_fd, "payload/liblsplant.so", dest_dir, request.uid,
                                  request.gid, 0700);
            }
        } else {
            LOGW("companion rejected destination or module fd");
        }
    }
    if (source_dir_fd >= 0) close(source_dir_fd);
    char ack = ok ? '1' : '0';
    send_all(client_fd, &ack, 1);
    close(client_fd);
    LOGI("companion copy %s", ok ? "ok" : "failed");
}

bool request_payload_copy(zygisk::Api* api, const std::string& app_data_dir, jint uid, jint gid) {
    if (app_data_dir.size() >= kMaxPath || !valid_app_data_dir(app_data_dir)) {
        LOGE("invalid app_data_dir");
        return false;
    }
    int companion_fd = api->connectCompanion();
    if (companion_fd < 0) {
        LOGE("connect companion failed");
        return false;
    }
    CompanionRequest request{};
    request.kind = kRequestCopyPayload;
    request.uid = static_cast<uint32_t>(uid);
    request.gid = static_cast<uint32_t>(gid);
    request.path_len = static_cast<uint32_t>(app_data_dir.size());
    memcpy(request.path, app_data_dir.c_str(), request.path_len);
    char ack = '0';
    const bool ok = send_all(companion_fd, &request, sizeof(request)) &&
                    recv_exact(companion_fd, &ack, 1) && ack == '1';
    close(companion_fd);
    if (!ok) LOGI("companion copy failed ack=%d", ack);
    return ok;
}

// ---- LSPlant bridge ------------------------------------------------------

using InitFn = bool (*)(JNIEnv*, const lsplant::InitInfo&);
using HookFn = jobject (*)(JNIEnv*, jobject, jobject, jobject);
using UnhookFn = bool (*)(JNIEnv*, jobject);
using IsHookedFn = bool (*)(JNIEnv*, jobject);

std::mutex g_lsplant_mutex;
bool g_lsplant_ready = false;
InitFn g_init = nullptr;
HookFn g_hook = nullptr;
UnhookFn g_unhook = nullptr;
IsHookedFn g_is_hooked = nullptr;
void* g_art_handle = nullptr;

void* inline_hooker(void* target, void* hooker) {
    uintptr_t page_size = static_cast<uintptr_t>(sysconf(_SC_PAGESIZE));
    uintptr_t aligned = reinterpret_cast<uintptr_t>(target) & ~(page_size - 1);
    mprotect(reinterpret_cast<void*>(aligned), page_size, PROT_READ | PROT_WRITE | PROT_EXEC);
    dobby_dummy_func_t origin = nullptr;
    if (DobbyHook(target, reinterpret_cast<dobby_dummy_func_t>(hooker), &origin) == RS_SUCCESS) {
        return reinterpret_cast<void*>(origin);
    }
    return nullptr;
}

bool inline_unhooker(void* func) { return DobbyDestroy(func) == RS_SUCCESS; }

bool init_lsplant(JNIEnv* env, const std::string& art_path, const std::string& lib_path) {
    std::lock_guard<std::mutex> lock(g_lsplant_mutex);
    if (g_lsplant_ready) return true;
    void* lsplant_handle = dlopen(lib_path.c_str(), RTLD_NOW | RTLD_LOCAL);
    if (lsplant_handle == nullptr) {
        LOGE("dlopen lsplant failed: %s", dlerror());
        return false;
    }
    g_init = reinterpret_cast<InitFn>(dlsym(lsplant_handle, "_ZN7lsplant2v24InitEP7_JNIEnvRKNS0_8InitInfoE"));
    g_hook = reinterpret_cast<HookFn>(dlsym(lsplant_handle, "_ZN7lsplant2v24HookEP7_JNIEnvP8_jobjectS4_S4_"));
    g_unhook = reinterpret_cast<UnhookFn>(dlsym(lsplant_handle, "_ZN7lsplant2v26UnHookEP7_JNIEnvP8_jobject"));
    g_is_hooked = reinterpret_cast<IsHookedFn>(dlsym(lsplant_handle, "_ZN7lsplant2v28IsHookedEP7_JNIEnvP8_jobject"));
    if (!g_init || !g_hook || !g_unhook) {
        LOGE("resolve lsplant symbols failed: %s", dlerror());
        return false;
    }
    g_art_handle = xdl_open(art_path.c_str(), XDL_DEFAULT);
    if (g_art_handle == nullptr) {
        LOGE("xdl_open %s failed", art_path.c_str());
        return false;
    }
    lsplant::InitInfo init_info{
        .inline_hooker = inline_hooker,
        .inline_unhooker = inline_unhooker,
        .art_symbol_resolver =
            [](std::string_view symbol) {
                return xdl_sym(g_art_handle, symbol.data(), nullptr)
                           ?: xdl_dsym(g_art_handle, symbol.data(), nullptr);
            },
        .art_symbol_prefix_resolver =
            [](std::string_view symbol) {
                return xdl_sym(g_art_handle, symbol.data(), nullptr)
                           ?: xdl_dsym_prefix(g_art_handle, symbol.data(), nullptr);
            },
        .executable_memory_allocator = nullptr,
        .executable_memory_recycler = nullptr,
    };
    if (!g_init(env, init_info)) {
        LOGE("lsplant Init failed");
        return false;
    }
    g_lsplant_ready = true;
    LOGI("LSPlant ready");
    return true;
}

// Keep the DEX buffers alive for the lifetime of the process: InMemoryDexClassLoader
// requires the ByteBuffer backing memory to stay valid after construction.
std::vector<std::vector<uint8_t>*> g_dex_buffers;

bool read_file(const std::string& path, std::vector<uint8_t>& out) {
    int fd = open(path.c_str(), O_RDONLY | O_CLOEXEC);
    if (fd < 0) return false;
    struct stat st{};
    if (fstat(fd, &st) != 0 || st.st_size <= 0 || st.st_size > 64 * 1024 * 1024) {
        close(fd);
        return false;
    }
    out.resize(static_cast<size_t>(st.st_size));
    size_t offset = 0;
    while (offset < out.size()) {
        ssize_t n = read(fd, out.data() + offset, out.size() - offset);
        if (n <= 0) {
            if (n < 0 && errno == EINTR) continue;
            close(fd);
            return false;
        }
        offset += static_cast<size_t>(n);
    }
    close(fd);
    return true;
}

bool register_zygisk_natives(JNIEnv* env, jobject class_loader, jclass native_class);

bool inject_payload(JNIEnv* env, const std::string& app_data_dir) {
    std::string dir = app_data_dir + "/" + kPayloadDir;
    std::string apk = dir + "/" + kPayloadApk;
    std::string lsplant = dir + "/" + kPayloadLsplant;
    if (!init_lsplant(env, "libart.so", lsplant)) return false;

    jclass class_loader_class = env->FindClass("java/lang/ClassLoader");
    if (!class_loader_class) return false;
    jmethodID get_system_loader = env->GetStaticMethodID(
        class_loader_class, "getSystemClassLoader", "()Ljava/lang/ClassLoader;");
    jmethodID load_class = env->GetMethodID(
        class_loader_class, "loadClass", "(Ljava/lang/String;)Ljava/lang/Class;");
    jobject parent = env->CallStaticObjectMethod(class_loader_class, get_system_loader);
    jclass in_memory_class = env->FindClass("dalvik/system/InMemoryDexClassLoader");
    if (!in_memory_class) return false;
    jmethodID ctor = env->GetMethodID(
        in_memory_class, "<init>", "(Ljava/nio/ByteBuffer;Ljava/lang/ClassLoader;)V");
    if (!ctor) return false;

    jobject loader = nullptr;
    int loaded_dex = 0;
    for (int index = 1; index <= 64; ++index) {
        std::string dex_path = dir + "/" + kPayloadDexPrefix;
        if (index > 1) dex_path += std::to_string(index);
        dex_path += ".dex";
        auto* bytes = new std::vector<uint8_t>();
        if (!read_file(dex_path, *bytes)) {
            delete bytes;
            if (index == 1) {
                LOGE("payload classes.dex missing: %s", dex_path.c_str());
                return false;
            }
            break;
        }
        g_dex_buffers.push_back(bytes);
        jobject buffer = env->NewDirectByteBuffer(bytes->data(), static_cast<jlong>(bytes->size()));
        jobject next_loader = env->NewObject(
            in_memory_class, ctor, buffer, loader ? loader : parent);
        if (!next_loader || env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
            LOGE("InMemoryDexClassLoader failed for %s", dex_path.c_str());
            return false;
        }
        if (loader) env->DeleteLocalRef(loader);
        loader = next_loader;
        loaded_dex++;
    }
    if (!loader || loaded_dex == 0) {
        LOGE("no payload dex loaded");
        return false;
    }
    jstring entry_name = env->NewStringUTF("io.github.haperwu.modernqq.zygisk.ZygiskEntry");
    jclass entry_class = static_cast<jclass>(env->CallObjectMethod(loader, load_class, entry_name));
    if (!entry_class || env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        LOGE("load ZygiskEntry failed");
        return false;
    }
    if (!register_zygisk_natives(env, loader, nullptr)) {
        LOGE("RegisterNatives failed");
        return false;
    }
    jmethodID init_method = env->GetStaticMethodID(entry_class, "init", "(Ljava/lang/String;)V");
    if (!init_method) {
        LOGE("ZygiskEntry.init(String) missing");
        env->ExceptionDescribe();
        env->ExceptionClear();
        return false;
    }
    jstring apk_path = env->NewStringUTF(apk.c_str());
    env->CallStaticVoidMethod(entry_class, init_method, apk_path);
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        LOGE("ZygiskEntry.init threw");
        return false;
    }
    LOGI("payload loaded dex_count=%d", loaded_dex);
    return true;
}

// ---- JNI methods on io.github.haperwu.modernqq.zygisk.ZygiskNative ----

jboolean native_init_lsplant(JNIEnv* env, jclass, jstring art_path, jstring lib_path) {
    return init_lsplant(env, jstring_to_string(env, art_path), jstring_to_string(env, lib_path))
               ? JNI_TRUE
               : JNI_FALSE;
}

jobject native_hook_executable(JNIEnv* env, jclass, jobject target, jobject hooker,
                               jobject callback) {
    if (!g_lsplant_ready || !g_hook) return nullptr;
    jobject backup = g_hook(env, target, hooker, callback);
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return nullptr;
    }
    return backup;
}

jboolean native_unhook_executable(JNIEnv* env, jclass, jobject target) {
    if (!g_lsplant_ready || !g_unhook) return JNI_FALSE;
    bool result = g_unhook(env, target);
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return JNI_FALSE;
    }
    return result ? JNI_TRUE : JNI_FALSE;
}

bool fetch_module_settings(int user_id, std::vector<uint8_t>& out) {
    if (g_api == nullptr) return false;
    int companion_fd = g_api->connectCompanion();
    if (companion_fd < 0) {
        LOGW("read settings: connect companion failed");
        return false;
    }
    CompanionRequest request{};
    request.kind = kRequestReadSettings;
    request.user_id = static_cast<uint32_t>(user_id);
    bool ok = send_all(companion_fd, &request, sizeof(request));
    uint32_t length = 0;
    if (ok) ok = recv_exact(companion_fd, &length, sizeof(length));
    if (!ok || length == 0 || length > kMaxSettingsBytes) {
        close(companion_fd);
        if (!ok) LOGW("read settings: invalid companion reply");
        else if (length > kMaxSettingsBytes) LOGE("read settings: reply too large %u", length);
        return false;
    }
    out.resize(length);
    ok = recv_exact(companion_fd, out.data(), out.size());
    close(companion_fd);
    if (!ok) {
        out.clear();
        LOGW("read settings: truncated reply");
        return false;
    }
    return true;
}

jbyteArray native_read_module_settings(JNIEnv* env, jclass, jint) {
    std::vector<uint8_t> data;
    {
        std::lock_guard<std::mutex> lock(g_settings_mutex);
        if (!g_cached_settings_loaded) {
            LOGE("read settings: preload missing");
            return nullptr;
        }
        data = g_cached_settings;
    }
    if (data.empty()) return nullptr;
    jbyteArray result = env->NewByteArray(static_cast<jsize>(data.size()));
    if (result == nullptr) return nullptr;
    env->SetByteArrayRegion(result, 0, static_cast<jsize>(data.size()),
                            reinterpret_cast<const jbyte*>(data.data()));
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return nullptr;
    }
    LOGI("read settings cache bytes=%zu", data.size());
    return result;
}

bool register_zygisk_natives(JNIEnv* env, jobject class_loader, jclass) {
    jclass loader_class = env->FindClass("java/lang/ClassLoader");
    jmethodID load_class = env->GetMethodID(
        loader_class, "loadClass", "(Ljava/lang/String;)Ljava/lang/Class;");
    jstring name = env->NewStringUTF("io.github.haperwu.modernqq.zygisk.ZygiskNative");
    jclass native_class = static_cast<jclass>(env->CallObjectMethod(class_loader, load_class, name));
    if (!native_class || env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return false;
    }
    const JNINativeMethod methods[] = {
        {"initLsPlant", "(Ljava/lang/String;Ljava/lang/String;)Z",
         reinterpret_cast<void*>(native_init_lsplant)},
        {"hookExecutable",
         "(Ljava/lang/reflect/Executable;Ljava/lang/Object;Ljava/lang/reflect/Method;)"
         "Ljava/lang/reflect/Executable;",
         reinterpret_cast<void*>(native_hook_executable)},
        {"unhookExecutable", "(Ljava/lang/reflect/Executable;)Z",
         reinterpret_cast<void*>(native_unhook_executable)},
        {"readModuleSettingsXml", "(I)[B",
         reinterpret_cast<void*>(native_read_module_settings)},
    };
    if (env->RegisterNatives(native_class, methods, 4) != JNI_OK) {
        env->ExceptionDescribe();
        env->ExceptionClear();
        return false;
    }
    return true;
}

}  // namespace

class ModernQQZygisk : public zygisk::ModuleBase {
  public:
    void onLoad(zygisk::Api* api, JNIEnv* env) override {
        api_ = api;
        env_ = env;
        g_api = api;
    }

    void preAppSpecialize(zygisk::AppSpecializeArgs* args) override {
        const std::string process = jstring_to_string(env_, args->nice_name);
        const std::string package = modernqq::host_paths::kPackage;
        const bool target = process == package || starts_with(process, package + ":");
        if (!target) {
            api_->setOption(zygisk::DLCLOSE_MODULE_LIBRARY);
            return;
        }
        data_dir_ = jstring_to_string(env_, args->app_data_dir);
        LOGI("preAppSpecialize process=%s dataDir=%s", process.c_str(), data_dir_.c_str());
        {
            const int user_id = args->uid / 100000;
            std::vector<uint8_t> settings;
            const bool ok = fetch_module_settings(user_id, settings);
            std::lock_guard<std::mutex> lock(g_settings_mutex);
            g_cached_settings = ok ? std::move(settings) : std::vector<uint8_t>{};
            g_cached_settings_loaded = true;
            LOGI("settings preload %s bytes=%zu user=%d", ok ? "ok" : "unavailable",
                 g_cached_settings.size(), user_id);
        }
        if (!request_payload_copy(api_, data_dir_, args->uid, args->gid)) {
            LOGE("payload copy failed, disabling injection for %s", process.c_str());
            api_->setOption(zygisk::DLCLOSE_MODULE_LIBRARY);
            return;
        }
        inject_ = true;
    }

    void postAppSpecialize(const zygisk::AppSpecializeArgs*) override {
        if (!inject_) return;
        if (!inject_payload(env_, data_dir_)) {
            LOGE("payload injection failed");
        }
    }

    void preServerSpecialize(zygisk::ServerSpecializeArgs*) override {
        api_->setOption(zygisk::DLCLOSE_MODULE_LIBRARY);
    }

  private:
    zygisk::Api* api_ = nullptr;
    JNIEnv* env_ = nullptr;
    std::string data_dir_;
    bool inject_ = false;
};

REGISTER_ZYGISK_MODULE(ModernQQZygisk)
REGISTER_ZYGISK_COMPANION(companion_entry)
