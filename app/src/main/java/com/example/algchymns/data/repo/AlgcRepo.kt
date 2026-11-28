package com.example.algchymns.data.repo

import com.example.algchymns.BuildConfig
import com.example.algchymns.data.db.hymn.HymnDao
import com.example.algchymns.data.db.hymn.HymnWithVersesEntity
import com.example.algchymns.data.remote.AlgcApiDataSource
import kotlinx.coroutines.flow.first


class AlgcRepo(
    private val hymnDao: HymnDao,
    private val algcDs: AlgcApiDataSource,
) {
    suspend fun getCachedHymns(): List<HymnWithVersesEntity>  {
        val allHymns = hymnDao.getAllHymnsWithVerses().first()
        return allHymns
    }


    suspend fun downloadHymns(): List<HymnWithVersesEntity>? {
        return try {
            val response = algcDs.safeFetchAllHymns()
            val maybeFetchedHymns = response?.allHymns ?: return null

            hymnDao.insertHymnsWithVerses(maybeFetchedHymns)
            getCachedHymns()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun searchForHymns(query: String): List<HymnWithVersesEntity> {
        return hymnDao.searchForHymns(query)
    }

    suspend fun refreshHymns(): List<HymnWithVersesEntity>? {
        return try {
            val response = algcDs.safeFetchAllHymns()
            val maybeFetchedHymns = response?.allHymns ?: return null

            hymnDao.replaceAllHymnsWithVerses(maybeFetchedHymns)
            getCachedHymns()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * asks the server for the latest app version.
     *
     * returns the download url if server has a newer version.
     *
     * else, `null`.
     */
    suspend fun getAppUpdateUrl(): String? {
        val response = algcDs.safeCheckForUpdates() ?: return null

        val latestVersionCode = response.latestVersionCode ?: return null
        val downloadUrl = response.downloadUrl ?: return null

        val installedVersionCode = BuildConfig.VERSION_CODE
        val isNewerVersionAvailable = latestVersionCode > installedVersionCode

        if (!isNewerVersionAvailable) return null

        return downloadUrl
    }
}