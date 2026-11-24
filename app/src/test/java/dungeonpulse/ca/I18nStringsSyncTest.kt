package dungeonpulse.ca

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

class I18nStringsSyncTest {
    private val resDir: File
        get() {
            val direct = File("src/main/res")
            return if (direct.exists()) direct else File("app/src/main/res")
        }

    @Test
    fun allSupportedLocalesDefineEveryDefaultStringKey() {
        val base = loadStringKeys(File(resDir, "values/strings.xml"))
        assertTrue("Default strings.xml should not be empty", base.isNotEmpty())

        val locales = listOf("values-pt-rBR", "values-es", "values-fr")
        for (locale in locales) {
            val file = File(resDir, "$locale/strings.xml")
            assertTrue("Missing $locale/strings.xml", file.exists())
            val localized = loadStringKeys(file)
            assertEquals("Key mismatch in $locale", base.keys, localized.keys)
            for ((key, value) in localized) {
                assertTrue("Blank string '$key' in $locale", value.isNotBlank())
            }
        }
    }

    private fun loadStringKeys(file: File): Map<String, String> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val nodes = doc.getElementsByTagName("string")
        val map = LinkedHashMap<String, String>()
        for (i in 0 until nodes.length) {
            val el = nodes.item(i) as Element
            map[el.getAttribute("name")] = el.textContent.trim()
        }
        return map
    }
}
