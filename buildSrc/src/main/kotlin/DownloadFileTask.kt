import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.nio.file.Files
import java.nio.file.StandardOpenOption

/**
 * @author Jire
 */
abstract class DownloadFileTask : DefaultTask() {

    @get:Input
    abstract val downloadName: Property<String>

    @get:Input
    abstract val downloadUrl: Property<String>

    @get:OutputFile
    abstract val downloadDestination: RegularFileProperty

    @TaskAction
    fun download() {
        val cache = downloadDestination.get().asFile.toPath()
        if (Files.notExists(cache)) {
            val downloadName = downloadName.get()

            logger.lifecycle("{} does not exist. Downloading...", downloadName)

            Files.createDirectories(cache.parent)

            val client = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build()

            val request = HttpRequest.newBuilder()
                .uri(URI.create(downloadUrl.get()))
                .GET()
                .build()

            client.sendAsync(
                request,
                HttpResponse.BodyHandlers.ofFile(
                    cache,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING,
                    StandardOpenOption.WRITE
                )
            ).join()

            logger.lifecycle(
                "{} download complete to: \"{}\"",
                downloadName,
                cache.toAbsolutePath()
            )
        }
    }

}
