package app.mapsvoice.patches.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

// Installing an APK from Files (1.13458 names in brackets): Files copies it to an installer session (hzn), opens the
// system's confirmation screen, and cancels the session ("Canceling…") when that screen's result isn't OK
// (hvh.a, case 6: `if (result.code != RESULT_OK) peer.installer.b()`). Android's installer (Android 10's
// PackageInstallerActivity) tells the session the user's answer and closes without a result, which reads as
// "cancelled", so Files cancelled installs right after the user pressed Install. That one call goes to
// FilesInstall.confirmationClosed instead, which cancels only a session that got no answer.

private const val FILES_INSTALL = "Lapp/mapsvoice/extension/FilesInstall;"
private val installLogger = Logger.getLogger("app.mapsvoice.patches.files.FilesInstallPatch")

/** The install state listener (hyn): its only field is the install screen's peer (hyo). */
internal object InstallStateFingerprint : Fingerprint(
    filters = listOf(
        string("Failed to load the package installation state."),
    ),
)

private fun Method.takesNothing() = parameterTypes.isEmpty() && returnType == "V"

@Suppress("unused")
val filesInstallPatch = patch(
    name = "Install apps",
    description = "Fixes installing APKs from Files by Google on head units, where it stopped with \"Canceling…\" " +
        "right after Install was pressed.",
) {
    compatibleWith(COMPATIBILITY_FILES)
    extendWith("extensions/extension.mpe")

    execute {
        val listener = InstallStateFingerprint.method.definingClass
        val peer = classDefBy(listener).fields.singleOrNull { !AccessFlags.STATIC.isSet(it.accessFlags) }?.type
            ?: throw PatchException("Install apps: no install screen in $listener")

        // Files' installer (hya): the peer's field whose interface has install, cancel (the only one of its own
        // methods without parameters or result: b) and the confirmation (Intent, launcher).
        val (installer, cancel) = classDefBy(peer).fields.mapNotNull { field ->
            val type = runCatching { classDefBy(field.type) }.getOrNull() ?: return@mapNotNull null
            if (!AccessFlags.INTERFACE.isSet(type.accessFlags)) return@mapNotNull null
            if (type.methods.none { it.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Intent;" }) {
                return@mapNotNull null
            }
            type.methods.singleOrNull { it.takesNothing() }?.let { field.type to it.name }
        }.singleOrNull() ?: throw PatchException("Install apps: no installer in $peer")

        // The confirmation screen's result: peer.installer.cancel().
        val found = mutableListOf<Triple<String, Method, Int>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val code = method.implementation?.instructions?.toList() ?: return@forEach
                for (i in 1 until code.size) {
                    if (code[i].opcode != Opcode.INVOKE_INTERFACE) continue
                    val call = code[i].getReference<MethodReference>() ?: continue
                    if (call.definingClass != installer || call.name != cancel ||
                        call.parameterTypes.isNotEmpty() || call.returnType != "V"
                    ) continue
                    val field = code[i - 1].getReference<FieldReference>() ?: continue
                    if (code[i - 1].opcode == Opcode.IGET_OBJECT && field.definingClass == peer && field.type == installer) {
                        found += Triple(classDef.type, method, i)
                    }
                }
            }
        }
        val (type, original, at) = found.singleOrNull()
            ?: throw PatchException("Install apps: ${found.size} cancels after the confirmation screen, expected 1")
        val method = mutableClassDefBy(type).methods.first {
            it.name == original.name && it.returnType == original.returnType &&
                it.parameterTypes.map(CharSequence::toString) == original.parameterTypes.map(CharSequence::toString)
        }
        val register = (method.instructions.toList()[at] as FiveRegisterInstruction).registerC
        method.replaceInstruction(
            at, "invoke-static { v$register }, $FILES_INSTALL->confirmationClosed(Ljava/lang/Object;)V",
        )

        mutableClassDefBy(FILES_INSTALL).methods.single { it.name == "cancel" }.addInstructions(
            0,
            """
                check-cast p0, $installer
                invoke-interface { p0 }, $installer->$cancel()V
                return-void
            """,
        )
        installLogger.info("Install apps: $installer->$cancel() after the confirmation screen replaced in $method")
    }
}
