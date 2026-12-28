package com.davidsimba.vintbeats.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `recent_collections` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`kind` TEXT NOT NULL, " +
                "`collectionId` TEXT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`thumbnailUrl` TEXT, " +
                "`artistId` TEXT, " +
                "`artistName` TEXT, " +
                "`playedAt` INTEGER NOT NULL)"
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS `index_recent_collections_kind_collectionId` " +
                "ON `recent_collections` (`kind`, `collectionId`)"
        )
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `listening_stats` (" +
                "`trackId` TEXT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`artist` TEXT NOT NULL, " +
                "`artistId` TEXT, " +
                "`thumbnailUrl` TEXT, " +
                "`plays` INTEGER NOT NULL, " +
                "`listenedMs` INTEGER NOT NULL, " +
                "`lastPlayedAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`trackId`))"
        )
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `saved_mixes` (" +
                "`playlistId` TEXT NOT NULL, " +
                "`title` TEXT NOT NULL, " +
                "`thumbnailUrl` TEXT, " +
                "`artistId` TEXT, " +
                "`artistName` TEXT, " +
                "`savedAt` INTEGER NOT NULL, " +
                "PRIMARY KEY(`playlistId`))"
        )
    }
}
