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


/*
 * Google MediaPipe Hair Segmenter (Apache-2.0).
 * Produces a two-class hair/background mask for local AR preview effects.
 */
val hairModelFile = file("$assetDir/hair_segmenter.tflite")
val hairModelUrl = "https://storage.googleapis.com/mediapipe-models/image_segmenter/hair_segmenter/float32/latest/hair_segmenter.tflite"
val hairExpectedSha256 = "2628cf3ce5f695f604cbea2841e00befcaa3624bf80caf3664bef2656d59bf84"

val downloadHairSegmenter = tasks.register("downloadHairSegmenter") {
    outputs.file(hairModelFile)
    onlyIf { !hairModelFile.exists() || hairModelFile.length() == 0L || hairModelFile.sha256Hex() != hairExpectedSha256 }
    doLast {
        hairModelFile.parentFile?.mkdirs()
        val temporaryFile = file("${hairModelFile.absolutePath}.tmp")
        try {
            URI(hairModelUrl).toURL().openStream().use { input ->
                Files.copy(input, temporaryFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
            val actual = temporaryFile.sha256Hex()
            if (actual != hairExpectedSha256) {
                throw GradleException("Hair Segmenter SHA-256 mismatch. Expected $hairExpectedSha256, received $actual")
            }
            Files.move(temporaryFile.toPath(), hairModelFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            temporaryFile.delete()
        }
    }
}

tasks.register("verifyHairSegmenter") {
    dependsOn(downloadHairSegmenter)
    doLast {
        if (!hairModelFile.exists() || hairModelFile.length() == 0L) {
            throw GradleException("Hair Segmenter model is missing or empty.")
        }
        val actual = hairModelFile.sha256Hex()
        if (actual != hairExpectedSha256) {
            throw GradleException("Hair Segmenter SHA-256 mismatch. Expected $hairExpectedSha256, received $actual")
        }
    }
}

tasks.named("preBuild") { dependsOn(downloadHairSegmenter) }
