package io.github.haperwu.modernqq.xposed

/** 群荣誉铭牌静态定义（取自 QQ `troop/honor/config/b` 默认配置表，真机核对 id/name/iconUrl/展示优先级）。 */
internal data class HonorBadgeDef(val id: Int, val name: String, val iconUrl: String, val priority: Int)

/** 群成员铭牌 ID 解析与头衔清洗（纯函数，不依赖宿主反射）。 */
internal object GroupHonorParser {
    val DEFAULT_BADGES: Map<Int, HonorBadgeDef> = linkedMapOf(
        1 to HonorBadgeDef(1, "龙王", "https://qq-ecommerce.cdn-go.cn/url/latest/defaultmode/qqgroup/9165/qecommerce_group_dragonking_0_small.png", 1),
        14 to HonorBadgeDef(14, "善财福禄寿", "https://qq-ecommerce.cdn-go.cn/url/latest/defaultmode/qqgroup/9165/qecommerce_group_caishen_0_small.png", 2),
        2 to HonorBadgeDef(2, "群聊之火", "https://qq-ecommerce.cdn-go.cn/url/latest/defaultmode/qqgroup/9165/qecommerce_group_groupflame1_0_small.png", 3),
        3 to HonorBadgeDef(3, "群聊炽焰", "https://qq-ecommerce.cdn-go.cn/url/latest/defaultmode/qqgroup/9165/qecommerce_group_groupflame2_0_small.png", 4),
        6 to HonorBadgeDef(6, "快乐源泉", "https://qq-ecommerce.cdn-go.cn/url/latest/defaultmode/qqgroup/9165/qecommerce_group_happysourse_0_small.png", 6),
        7 to HonorBadgeDef(7, "学术新星", "https://sola.gtimg.cn/aoi/sola/20200515140645_j0X6gbuHNP.png", 7),
        8 to HonorBadgeDef(8, "顶尖学霸", "https://sola.gtimg.cn/aoi/sola/20200515140639_0CtWOpfVzK.png", 8),
        9 to HonorBadgeDef(9, "至尊学神", "https://sola.gtimg.cn/aoi/sola/20200515140628_P8UEYBjMBT.png", 9),
        10 to HonorBadgeDef(10, "一笔当先", "https://sola.gtimg.cn/aoi/sola/20200515140654_4r94tSCdaB.png", 10),
        13 to HonorBadgeDef(13, "壕礼皇冠", "https://sola.gtimg.cn/aoi/sola/20200930154050_juZOAMg7pt.png", 12),
    )

    /**
     * `MemberInfo.groupHonor` 字节为 GroupUserCardHonor PB：
     * field 1（wire tag `0x08` = 非打包 repeated uint32，`0x0a` = packed uint32）为铭牌 id 列表；
     * field 2（wire tag `0x10`）为等级字段，不当作铭牌 id。
     */
    fun parseBadgeIds(bytes: ByteArray?): List<Int> {
        if (bytes == null || bytes.isEmpty()) return emptyList()
        val out = LinkedHashSet<Int>()
        var i = 0
        var groupDepth = 0
        fun readVarint(limitExclusive: Int = bytes.size): Long? {
            var shift = 0
            var value = 0L
            while (i < limitExclusive && shift < 64) {
                val b = bytes[i].toInt() and 0xff
                i++
                value = value or ((b and 0x7f).toLong() shl shift)
                if (b and 0x80 == 0) return value
                shift += 7
            }
            return null
        }
        while (i < bytes.size) {
            val tag = readVarint() ?: return out.toList()
            val wireType = tag.toInt() and 7
            val fieldNumber = tag ushr 3
            if (groupDepth == 0 && fieldNumber == 1L && wireType == 0) {
                val v = readVarint() ?: return out.toList()
                if (v in 1..100000) out.add(v.toInt())
            } else if (groupDepth == 0 && fieldNumber == 1L && wireType == 2) {
                val len = readVarint() ?: return out.toList()
                if (len < 0L || len > (bytes.size - i).toLong()) return out.toList()
                val end = i + len.toInt()
                while (i < end) {
                    val v = readVarint(end)
                    if (v == null) {
                        i = end
                        break
                    }
                    if (v in 1..100000) out.add(v.toInt())
                }
                i = end
            } else {
                // 非目标字段或 group 内部字段按 wire type 跳过，保证健壮不越界。
                when (wireType) {
                    0 -> { readVarint() ?: return out.toList() }
                    1 -> i = (i.toLong() + 8L).coerceAtMost(bytes.size.toLong()).toInt()
                    2 -> {
                        val len = readVarint() ?: return out.toList()
                        if (len < 0L || len > (bytes.size - i).toLong()) return out.toList()
                        i += len.toInt()
                    }
                    3 -> groupDepth++
                    4 -> {
                        if (groupDepth == 0) return out.toList()
                        groupDepth--
                    }
                    5 -> i = (i.toLong() + 4L).coerceAtMost(bytes.size.toLong()).toInt()
                    else -> return out.toList()
                }
            }
        }
        return out.toList()
    }

    fun sortedKnownIds(ids: List<Int>): List<Int> = ids
        .mapNotNull { DEFAULT_BADGES[it] }
        .sortedWith(compareBy({ it.priority }, { it.id }))
        .map { it.id }
        .distinct()

    /**
     * 清洗内核头衔字符串中混入的脏字节（实测部分非头衔成员返回含 \u0014 / 私用区 / Latin 扩展乱码的字符串）。
     * 仅保留中文、中英文常用标点、ASCII 可见字符与常见 emoji；其余一律剔除。
     */
    fun cleanSpecialTitle(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val cp = raw.codePointAt(i)
            val keep = cp in 0x20..0x7E ||
                cp in 0x3400..0x9FFF ||
                cp in 0x3000..0x303F ||
                cp in 0xFF01..0xFF5E ||
                cp == 0x00B7 ||
                cp in 0x2300..0x23FF ||
                cp in 0x2600..0x27BF ||
                cp in 0x2B00..0x2BFF ||
                (cp == 0x20E3 && sb.isNotEmpty() && (sb.last() in '0'..'9' || sb.last() == '#' || sb.last() == '*')) ||
                cp in 0xFE00..0xFE0F ||
                cp in 0x1F000..0x1FAFF
            if (keep) {
                if (sb.length + Character.charCount(cp) > 12) break
                sb.appendCodePoint(cp)
            }
            i += Character.charCount(cp)
        }
        return sb.toString().trim()
    }
}
