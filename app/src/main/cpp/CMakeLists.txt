cmake_minimum_required(VERSION 3.22)
project(modernqq_zygisk LANGUAGES C CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

find_package(Python3 COMPONENTS Interpreter REQUIRED)
set(HOST_PATHS_SOURCE "${CMAKE_CURRENT_SOURCE_DIR}/../java/io/github/haperwu/modernqq/xposed/HostPaths.kt")
set(HOST_PATHS_HEADER "${CMAKE_CURRENT_BINARY_DIR}/generated/host_paths.h")
execute_process(
    COMMAND ${Python3_EXECUTABLE} "${CMAKE_CURRENT_SOURCE_DIR}/../../../../tools/gen_host_paths_header.py"
            --source "${HOST_PATHS_SOURCE}" --output "${HOST_PATHS_HEADER}"
    RESULT_VARIABLE HOST_PATHS_RESULT
)
if(NOT HOST_PATHS_RESULT EQUAL 0)
    message(FATAL_ERROR "gen_host_paths_header.py failed: ${HOST_PATHS_RESULT}")
endif()

set(DOBBY_GENERATE_SHARED OFF CACHE BOOL "" FORCE)
set(DOBBY_DEBUG OFF CACHE BOOL "" FORCE)
set(BUILD_EXAMPLE OFF CACHE BOOL "" FORCE)
set(BUILD_TEST OFF CACHE BOOL "" FORCE)
set(Plugin.SymbolResolver ON CACHE BOOL "" FORCE)
add_subdirectory(third_party/Dobby dobby_build EXCLUDE_FROM_ALL)

add_library(xdl STATIC
    third_party/xdl/xdl_prefix.c
    third_party/xdl/xdl_iterate.c
    third_party/xdl/xdl_linker.c
    third_party/xdl/xdl_lzma.c
    third_party/xdl/xdl_util.c
)
target_include_directories(xdl PUBLIC third_party/xdl/include third_party/xdl)
target_compile_options(xdl PRIVATE -w)

add_library(modernqq_zygisk SHARED zygisk.cpp)
target_compile_features(modernqq_zygisk PRIVATE cxx_std_20)
target_include_directories(modernqq_zygisk PRIVATE
    "${CMAKE_CURRENT_BINARY_DIR}/generated"
    third_party/lsplant/include
    third_party/Dobby/include
    third_party/xdl/include
)
target_compile_options(modernqq_zygisk PRIVATE -Wall -Wextra -Wno-unused-parameter)
target_link_libraries(modernqq_zygisk PRIVATE dobby xdl log dl)
target_link_options(modernqq_zygisk PRIVATE "-Wl,-z,max-page-size=16384" "-Wl,-z,common-page-size=16384")
