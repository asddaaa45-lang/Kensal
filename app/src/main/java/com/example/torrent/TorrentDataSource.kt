package com.example.torrent

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import java.io.EOFException
import java.io.IOException
import java.io.RandomAccessFile
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Custom AndroidX Media3 [DataSource] streaming directly from [TorrentEngine]'s local active file
 * with random-access seeking, sliding piece prioritization, and zero full-file RAM buffering.
 */
@UnstableApi
class TorrentDataSource : BaseDataSource(/* isNetwork = */ true) {

    private var currentUri: Uri? = null
    private var raf: RandomAccessFile? = null
    private var readPosition: Long = 0L
    private var bytesRemaining: Long = 0L
    private val closedFlag = AtomicBoolean(false)

    override fun open(dataSpec: DataSpec): Long {
        closedFlag.set(false)
        currentUri = dataSpec.uri
        transferInitializing(dataSpec)

        val file = TorrentEngine.getActiveLocalFile()
            ?: throw IOException("No active torrent video file available")
        val fileSize = TorrentEngine.getActiveFileSize().takeIf { it > 0L } ?: file.length()
        if (fileSize <= 0L) {
            throw IOException("Torrent video size is not ready yet")
        }

        val startPos = dataSpec.position.coerceAtLeast(0L)
        if (startPos > fileSize) {
            throw EOFException("Seek position ($startPos) exceeds file size ($fileSize)")
        }

        // Trigger immediate piece priority around the requested seek offset before reading
        TorrentEngine.prioritizeForReadPosition(startPos)
        if (!TorrentEngine.awaitByteAvailable(startPos, isCancelled = { closedFlag.get() })) {
            throw IOException("Timed out waiting for torrent piece at offset $startPos")
        }

        val opened = RandomAccessFile(file, "r")
        opened.seek(startPos)
        raf = opened
        readPosition = startPos
        bytesRemaining = if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
            minOf(dataSpec.length, fileSize - startPos)
        } else {
            fileSize - startPos
        }
        transferStarted(dataSpec)
        return bytesRemaining
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining == 0L) return C.RESULT_END_OF_INPUT
        if (closedFlag.get()) return C.RESULT_END_OF_INPUT

        val handleRaf = raf ?: throw IOException("TorrentDataSource is not open")
        val bytesToRead = minOf(length.toLong(), bytesRemaining).toInt()

        // Ensure current target piece is actually downloaded and verified on disk
        if (!TorrentEngine.awaitByteAvailable(readPosition, isCancelled = { closedFlag.get() })) {
            if (closedFlag.get()) return C.RESULT_END_OF_INPUT
            throw IOException("Insufficient torrent seeders or network interrupted while buffering")
        }

        val readCount = synchronized(this) {
            if (closedFlag.get()) return C.RESULT_END_OF_INPUT
            handleRaf.seek(readPosition)
            handleRaf.read(buffer, offset, bytesToRead)
        }
        if (readCount == -1) {
            return C.RESULT_END_OF_INPUT
        }
        readPosition += readCount
        bytesRemaining -= readCount
        bytesTransferred(readCount)
        return readCount
    }

    override fun getUri(): Uri? = currentUri

    override fun close() {
        closedFlag.set(true)
        currentUri = null
        val toClose = raf
        raf = null
        if (toClose != null) {
            runCatching { toClose.close() }
        }
        transferEnded()
    }

    class Factory : DataSource.Factory {
        override fun createDataSource(): DataSource = TorrentDataSource()
    }
}
