/**
 * Pulse 2D engine.
 *
 * (c) 2026 Gilson Junior
 */
package dungeonpulse.ca.pulse.level

import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

/**
 * One object from a Pulse level XML file.
 *
 * @property kind type name
 * @property x world X
 * @property y world Y
 * @property properties extra attributes
 */
data class LevelObject(
    val kind: String,
    val x: Float,
    val y: Float,
    val properties: Map<String, String>,
)

/**
 * Parsed level. AndEngine SAX LevelLoader equivalent, without tying objects to engine entities.
 *
 * Typical document:
 * ```
 * <level name="dock">
 *   <object type="spawner" x="800" y="120" rate="2"/>
 * </level>
 * ```
 */
data class LevelDocument(
    val name: String,
    val objects: List<LevelObject>,
)

object LevelLoader {
    /**
     * Parses [xml].
     *
     * @param xml document
     */
    fun parse(xml: String): LevelDocument {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(xml.byteInputStream())
        val root = document.documentElement
        val name = root.getAttribute("name").ifEmpty { "level" }
        val objects = ArrayList<LevelObject>()
        val children = root.childNodes
        for (index in 0 until children.length) {
            val node = children.item(index)
            if (node !is Element || node.tagName != "object") continue
            val properties = HashMap<String, String>()
            val attributes = node.attributes
            for (attr in 0 until attributes.length) {
                val item = attributes.item(attr)
                properties[item.nodeName] = item.nodeValue
            }
            objects += LevelObject(
                kind = node.getAttribute("type").ifEmpty { "object" },
                x = node.getAttribute("x").toFloatOrNull() ?: 0f,
                y = node.getAttribute("y").toFloatOrNull() ?: 0f,
                properties = properties,
            )
        }
        return LevelDocument(name, objects)
    }
}
