/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.tile

import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.Base64
import java.util.zip.GZIPInputStream
import java.util.zip.InflaterInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * Orthogonal TMX map (CSV, XML tiles, Base64, gzip, zlib).
 *
 * Typical use:
 * ```
 * val tmx = TmxLoader.parse(xml)
 * val map = tmx.toTileMap(tileset)
 * ```
 */
data class TmxMap(
    val columns: Int,
    val rows: Int,
    val tileWidth: Int,
    val tileHeight: Int,
    val layers: List<TileLayer>,
    val firstGid: Int = 1,
) {
    /**
     * Builds a drawable [TileMap] using [tileset] keyed by GID.
     *
     * @param tileset gid to region
     */
    fun toTileMap(tileset: Map<Int, dungeonpulse.ca.pulse.gfx.TextureRegion>): TileMap =
        TileMap(tileWidth.toFloat(), tileHeight.toFloat(), layers, tileset)
}

object TmxLoader {
    /**
     * Parses a TMX XML document.
     *
     * @param xml document text
     */
    fun parse(xml: String): TmxMap = parse(xml.byteInputStream())

    /**
     * Parses a TMX XML stream.
     *
     * @param stream XML bytes
     */
    fun parse(stream: InputStream): TmxMap {
        val factory = DocumentBuilderFactory.newInstance()
        factory.isNamespaceAware = false
        val document = factory.newDocumentBuilder().parse(stream)
        val map = document.documentElement
        val columns = map.getAttribute("width").toIntOrZero()
        val rows = map.getAttribute("height").toIntOrZero()
        val tileWidth = map.getAttribute("tilewidth").toIntOrZero()
        val tileHeight = map.getAttribute("tileheight").toIntOrZero()
        var firstGid = 1
        val layers = ArrayList<TileLayer>()
        val children = map.childNodes
        for (index in 0 until children.length) {
            val node = children.item(index)
            if (node !is Element) continue
            when (node.tagName) {
                "tileset" -> firstGid = node.getAttribute("firstgid").toIntOrNull() ?: firstGid
                "layer" -> layers += readLayer(node, columns, rows)
            }
        }
        return TmxMap(columns, rows, tileWidth, tileHeight, layers, firstGid)
    }

    private fun readLayer(layer: Element, defaultColumns: Int, defaultRows: Int): TileLayer {
        val name = layer.getAttribute("name").ifEmpty { "layer" }
        val columns = layer.getAttribute("width").toIntOrNull() ?: defaultColumns
        val rows = layer.getAttribute("height").toIntOrNull() ?: defaultRows
        val dataNodes = layer.getElementsByTagName("data")
        val gids = if (dataNodes.length == 0) {
            IntArray(columns * rows)
        } else {
            val data = dataNodes.item(0) as Element
            val encoding = data.getAttribute("encoding")
            val compression = data.getAttribute("compression")
            when (encoding) {
                "csv" -> parseCsv(data.textContent, columns * rows)
                "base64" -> parseBase64(data.textContent, compression, columns * rows)
                else -> parseXmlTiles(data, columns * rows)
            }
        }
        return TileLayer(name, columns, rows, gids)
    }

    private fun parseCsv(text: String, size: Int): IntArray {
        val values = text.split(',', '\n', '\r')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { it.toInt() }
        return IntArray(size) { index -> values.getOrElse(index) { 0 } }
    }

    private fun parseBase64(text: String, compression: String, size: Int): IntArray {
        val raw = Base64.getDecoder().decode(text.trim())
        val inflated = when (compression) {
            "gzip" -> GZIPInputStream(ByteArrayInputStream(raw)).readBytes()
            "zlib" -> InflaterInputStream(ByteArrayInputStream(raw)).readBytes()
            else -> raw
        }
        val gids = IntArray(size)
        var offset = 0
        for (index in 0 until size) {
            if (offset + 4 > inflated.size) break
            val gid = (inflated[offset].toInt() and 0xFF) or
                ((inflated[offset + 1].toInt() and 0xFF) shl 8) or
                ((inflated[offset + 2].toInt() and 0xFF) shl 16) or
                ((inflated[offset + 3].toInt() and 0xFF) shl 24)
            gids[index] = gid
            offset += 4
        }
        return gids
    }

    private fun parseXmlTiles(data: Element, size: Int): IntArray {
        val gids = IntArray(size)
        val tiles = data.getElementsByTagName("tile")
        for (index in 0 until minOf(size, tiles.length)) {
            val tile = tiles.item(index) as Element
            gids[index] = tile.getAttribute("gid").toIntOrZero()
        }
        return gids
    }

    private fun String.toIntOrZero(): Int = toIntOrNull() ?: 0
}
