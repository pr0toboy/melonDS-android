package me.magnum.melonds.common.cheats

import me.magnum.melonds.domain.model.CheatDatabase
import me.magnum.melonds.domain.model.Game
import me.magnum.melonds.impl.XmlCheatDatabaseSAXHandler
import javax.xml.parsers.SAXParserFactory

class XmlCheatDatabaseParser : CheatDatabaseParser {
    override fun parseCheatDatabase(databaseStream: ProgressTrackerInputStream, parseListener: CheatDatabaseParserListener) {
        val saxFactory = SAXParserFactory.newInstance().apply {
            // Cheat database files come from user-supplied sources. Disable DTDs
            // and external entities to prevent XXE (file:/// reads via crafted XML).
            setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            setFeature("http://xml.org/sax/features/external-general-entities", false)
            setFeature("http://xml.org/sax/features/external-parameter-entities", false)
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
            isXIncludeAware = false
            isNamespaceAware = false
        }
        val parser = saxFactory.newSAXParser()
        val handler = XmlCheatDatabaseSAXHandler(object : XmlCheatDatabaseSAXHandler.HandlerListener {
            override fun onCheatDatabaseParseStart(databaseName: String): CheatDatabase {
                return parseListener.onDatabaseParseStart(databaseName)
            }

            override fun onGameParseStart(gameName: String) {
                parseListener.onGameParseStart(gameName)
            }

            override fun onGameParsed(game: Game) {
                parseListener.onGameParsed(game)
            }

            override fun onParseComplete() {
                parseListener.onParseComplete()
            }
        })
        parser.parse(databaseStream, handler)
    }
}