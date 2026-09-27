package com.cookie.files

import com.google.gson.Gson
import com.sun.org.apache.xpath.internal.operations.Bool
import java.awt.Desktop
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

object FileManager {
    const val DEFAULT_DATA_FILE = """
{
    "playlists": []
}
    """
    init {
        try {
            Files.createDirectories(Paths.get(getDataDirectory()))
            Files.createFile(Paths.get(getDataFileDirectory()))
            Files.createDirectories(Paths.get(getSongDirectory()))
        } catch (e: Exception) {}
    }

    interface SongBarResolvable {
        fun getFiltered(
            filter: (SongBarResolvable) -> Boolean
        ): SongBarResolvable?
    }

    class SongDirectory(
        val name: String,
        val children: MutableList<SongBarResolvable> = mutableListOf()
    ) : SongBarResolvable {

        fun add(child: SongBarResolvable) {
            children.add(child)
        }

        override fun getFiltered(
            filter: (SongBarResolvable) -> Boolean
        ): SongBarResolvable? {
            val filteredChildren = children.mapNotNull {
                it.getFiltered(filter)
            }

            return if (filteredChildren.isEmpty()) {
                null
            } else {
                SongDirectory(
                    name = name,
                    children = filteredChildren.toMutableList()
                )
            }
        }
    }

    class SongDisplayable(
        val name: String,
        val path: String
    ) : SongBarResolvable {

        override fun getFiltered(
            filter: (SongBarResolvable) -> Boolean
        ): SongBarResolvable? {
            return if (filter(this)) this else null
        }
    }

    class PlaylistElement (
        val song: String,
        val order: Int
    )

    class Playlist (
        val name: String,
        val elements: MutableList<PlaylistElement> = mutableListOf<PlaylistElement>()
    ) {
        fun addSong (
            song: String
        ) {
            elements.add(PlaylistElement(song, elements.size))
        }

        override fun toString(): String {
            return "$name -> [${elements.joinToString(", ")}]"
        }
    }

    class ChimesData (
        val playlists: MutableList<Playlist> = mutableListOf<Playlist>()
    )

    private var data: ChimesData = ChimesData()

    fun getDataDirectory(): String { return "./chimes" }
    fun getSongDirectory(): String { return "${getDataDirectory()}/songs" }
    fun getDataFileDirectory(): String { return "${getDataDirectory()}/data.json" }

    private fun initData () {
        val file = File(getDataFileDirectory())

        file.writeText(DEFAULT_DATA_FILE, Charsets.UTF_8)
    }

    fun loadData () {
        val dataFile = File(getDataFileDirectory())

        try {
            data = Gson().fromJson(dataFile.readText(Charsets.UTF_8), ChimesData::class.java)

            if (data == null) {
                initData()
                loadData()

                return
            }

            println(data)

        } catch (e: Exception) {
            error("Error while reading playlists.json $e")
        }
    }

    fun saveData () {
        val file = File(getDataFileDirectory())

        file.writeText(Gson().toJson(data))
    }

    private fun getSongTree(): SongDirectory {
        return buildDirectory(File(getSongDirectory()))
    }

    private fun buildDirectory(directory: File): SongDirectory {
        val result = SongDirectory(directory.name)

        directory
            .listFiles()
            ?.sortedBy { it.name.lowercase() }
            ?.forEach { file ->
                when {
                    file.isDirectory -> {
                        result.add(buildDirectory(file))
                    }

                    file.isFile && file.extension.equals("mp3", ignoreCase = true) -> {
                        result.add(
                            SongDisplayable(
                                name = file.name,
                                path = file.absolutePath
                            )
                        )
                    }
                }
            }

        return result
    }

    fun searchSongs (
        search: String,
        limit: Int
    ): SongDirectory? {
        try {
            return getSongTree().getFiltered { (it as SongDisplayable).name.contains(search) } as SongDirectory
        } catch (e: Exception) {
            return null
        }
    }

    fun createPlaylist (
        name: String
    ): Playlist {
        if (getPlaylist(name) != null) {
            error("A playlist with that name already exists")
        }
        val playlist = Playlist(name)

        data.playlists.add(playlist)

        return playlist
    }

    fun openFolder (folder: File) {
        Desktop.getDesktop().open(folder)
    }

    fun openSongsFolder () {
        openFolder(File(getSongDirectory()))
    }

    fun getPlaylist (
        name: String
    ): Playlist? {
        return data.playlists.firstOrNull { pl -> pl.name == name }
    }

    fun deletePlaylist (
        playlist: Playlist
    ) {
        data.playlists.removeIf { pl -> pl == playlist }
    }
}