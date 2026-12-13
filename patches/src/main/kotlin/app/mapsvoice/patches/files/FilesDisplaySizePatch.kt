package app.mapsvoice.patches.files

import app.mapsvoice.patches.settings.addToBydSettings
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

// Display size (Files). Ported from the Maps patch of the same name (based on fangkampanat's UI density).
//
// 1. Density: Files' Application (the manifest's) and its launcher activity: walking up from each, the last class of
//    Files' code that has attachBaseContext(Context) (Files_Application; for the activities AppCompatActivity, shared
//    by all of them, Settings too) passes its context through DisplaySize first, so Files' resources use the chosen
//    density.
// 2. The choice: Settings › Morphe BYD Settings › Display size (settings/BydSettingsRow.kt adds the row).

private const val DISPLAY_SIZE = "Lapp/mapsvoice/extension/display/DisplaySize;"
private const val CONTEXT = "Landroid/content/Context;"
private val logger = Logger.getLogger("app.mapsvoice.patches.files.FilesDisplaySizePatch")

@Suppress("unused")
val filesDisplaySizePatch = patch(
    name = "Display size",
    description = "Lets you choose Files' display size, for Files only, in Settings › Morphe BYD Settings › " +
        "Display size: from 75% to 150% of the system's size. Files restarts to use it.",
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        wrapContexts()
        addToBydSettings(DISPLAY_SIZE)
    }
}

private fun wrapContexts() {
    var application: String? = null
    var launcher: String? = null
    resourceXml("AndroidManifest.xml").use { manifest ->
        val app = manifest.elements("application").first()
        val pkg = manifest.root.attribute("package") ?: ""
        fun full(name: String?) = name?.let { if (it.startsWith(".")) pkg + it else it }
        application = full(app.attribute("android:name"))
        launcher = full(app.children("activity").firstOrNull { activity ->
            activity.children("intent-filter").any { filter ->
                filter.children("action").any { it.attribute("android:name") == "android.intent.action.MAIN" } &&
                    filter.children("category").any { it.attribute("android:name") == "android.intent.category.LAUNCHER" }
            }
        }?.attribute("android:name"))
    }

    listOf(application to "wrap", launcher to "wrapActivity").forEach { (name, entry) ->
        name ?: throw PatchException("Display size: Files' manifest has no ${if (entry == "wrap") "Application" else "launcher activity"}")
        // The last (closest to the framework) class of Files' code with attachBaseContext(Context).
        var found: String? = null
        var type: String? = "L" + name.replace('.', '/') + ";"
        while (type != null) {
            val def = classDefByOrNull(type) ?: break
            if (def.methods.any { it.isAttachBaseContext() && it.implementation != null }) found = type
            type = def.superclass
        }
        found ?: throw PatchException("Display size: no attachBaseContext in Files' code above $name")
        mutableClassDefBy(found).methods.single { it.isAttachBaseContext() }.addInstructions(
            0,
            """
                invoke-static { p1 }, $DISPLAY_SIZE->$entry($CONTEXT)$CONTEXT
                move-result-object p1
            """,
        )
        logger.info("Display size: $entry in $found->attachBaseContext (from $name)")
    }
}

private fun com.android.tools.smali.dexlib2.iface.Method.isAttachBaseContext() =
    name == "attachBaseContext" && returnType == "V" &&
        parameterTypes.map(CharSequence::toString) == listOf(CONTEXT)
