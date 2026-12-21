/*
 * Copyright © All Contributors. See LICENSE and AUTHORS in the root directory for details.
 */

package at.bitfire.davdroid.db

import androidx.annotation.StringDef
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.ktor.http.Url

@Retention(AnnotationRetention.SOURCE)
@StringDef(Service.TYPE_CALDAV, Service.TYPE_CARDDAV)
annotation class ServiceType

/**
 * A service entity.
 *
 * Services represent accounts and are unique. They are of type CardDAV or CalDAV and may have an associated principal.
 *
 * The type describes the kind of data (contacts or calendars). If [jmapSessionUrl] is set, the data is
 * synchronized over JMAP instead of CardDAV/CalDAV.
 */
@Entity(
    tableName = "service",
    indices = [
        // only one service per type and account - either id or name
        Index("accountName", "type", unique = true),
        Index("accountId", "type", unique = true)
    ],
    foreignKeys = [
        ForeignKey(
            entity = DbAccount::class,
            parentColumns = ["id"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Service(
    @PrimaryKey(autoGenerate = true)
    val id: Long,

    @Deprecated("Use accountId instead")
    val accountName: String?,
    val accountId: Long? = null,

    @ServiceType
    val type: String,

    val principal: Url? = null,

    /** JMAP session resource URL; *null* for CalDAV/CardDAV services */
    val jmapSessionUrl: Url? = null,

    /** JMAP account ID (within the session) that holds the data of this service */
    val jmapAccountId: String? = null,

    /** JMAP Web Push: VAPID public key of the server (`urn:ietf:params:jmap:webpush-vapid`), if available */
    val jmapPushVapidKey: String? = null,

    /** JMAP push: ID of the `PushSubscription` that is registered at the server */
    val jmapPushSubscriptionId: String? = null,

    /** JMAP push: push resource (= UnifiedPush endpoint) that has been used for [jmapPushSubscriptionId] */
    val jmapPushEndpoint: String? = null,

    /** JMAP push: when [jmapPushSubscriptionId] expires (timestamp in epoch seconds) */
    val jmapPushExpires: Long? = null
) {

    /** Whether this service is synchronized over JMAP (instead of CalDAV/CardDAV). */
    fun isJmap(): Boolean =
        jmapSessionUrl != null && jmapAccountId != null


    init {
        // Make sure always accountName or accountId is set, but not both.
        @Suppress("DEPRECATION")
        require((accountName == null) xor (accountId == null)) {
            "Either accountName or accountId must be set, but not both."
        }
    }

    companion object {
        const val TYPE_CALDAV = "caldav"
        const val TYPE_CARDDAV = "carddav"
    }

}