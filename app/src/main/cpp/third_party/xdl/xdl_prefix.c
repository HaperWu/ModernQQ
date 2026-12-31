// xDL prefix resolver, adapted from LSPlant's test helper.
#include <string.h>
#include "xdl.c"

void *xdl_dsym_prefix(void *handle, const char *symbol, size_t *symbol_size) {
    if (handle == NULL || symbol == NULL) return NULL;
    if (symbol_size != NULL) *symbol_size = 0;
    xdl_t *self = (xdl_t *)handle;
    xdl_ensure_symtab_loaded(self);
    if (self->symtab == NULL) return NULL;
    size_t symbol_len = strlen(symbol);
    for (size_t i = 0; i < self->symtab_cnt; i++) {
        ElfW(Sym) *sym = self->symtab + i;
        if (!XDL_SYMTAB_IS_EXPORT_SYM(sym->st_shndx)) continue;
        if (sym->st_name >= self->strtab_sz) continue;
        if (!xdl_dsym_is_match(self->strtab + sym->st_name, symbol, symbol_len) &&
            !xdl_util_starts_with(self->strtab + sym->st_name, symbol)) {
            continue;
        }
        return xdl_resolve_symbol_address(self, sym, symbol_size);
    }
    return NULL;
}
