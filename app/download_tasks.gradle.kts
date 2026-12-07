/*
 * Adapted from the Google AI Edge MediaPipe Face Landmarker Android sample.
 * Apache License 2.0: https://www.apache.org/licenses/LICENSE-2.0
 */
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

val assetDir = extra["ASSET_DIR"] as String

fun File.sha256Hex(): String {
    val digest = MessageDigest.getInstance("SHA-256")
    inputStream().use { input ->
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count <= 0) break
            digest.update(buffer, 0, count)
        }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
}

val modelFile = file("$assetDir/face_landmarker.task")
val modelUrl = "https://huggingface.co/litert-community/MediaPipe-FaceLandmarker/resolve/cfb66f449dc5cb9f8dada3d52174d4cdae1c9ef1/face_landmarker.task"
val expectedSha256 = "64184e229b263107bc2b804c6625db1341ff2bb731874b0bcc2fe6544e0bc9ff"

val downloadFaceLandmarker = tasks.register("downloadFaceLandmarker") {
    outputs.file(modelFile)
    onlyIf { !modelFile.exists() || modelFile.length() == 0L }
    doLast {
        modelFile.parentFile?.mkdirs()
        val temporaryFile = file("${modelFile.absolutePath}.tmp")
        try {
            URI(modelUrl).toURL().openStream().use { input ->
                Files.copy(input, temporaryFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            val actual = temporaryFile.sha256Hex()
            if (actual != expectedSha256) {
                throw GradleException("Face Landmarker SHA-256 mismatch. Expected $expectedSha256, received $actual")
            }
            Files.move(temporaryFile.toPath(), modelFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            temporaryFile.delete()
        }
    }
}

tasks.register("verifyFaceLandmarker") {
    dependsOn(downloadFaceLandmarker)
    doLast {
        if (!modelFile.exists() || modelFile.length() == 0L) {
            throw GradleException("Face Landmarker model is missing or empty.")
        }
        val actual = modelFile.sha256Hex()
        if (actual != expectedSha256) {
            throw GradleException("Face Landmarker SHA-256 mismatch. Expected $expectedSha256, received $actual")
        }
    }
}

tasks.named("preBuild") { dependsOn(downloadFaceLandmarker) }
