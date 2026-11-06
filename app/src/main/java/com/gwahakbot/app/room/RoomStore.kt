package com.gwahakbot.app.room

import android.content.Context
import com.gwahakbot.app.data.ProgressRepository
import kotlinx.coroutines.flow.first

// 방 상태 저장: 산 스킨, 가구마다 고른 스킨, 직전에 방문한 마스코트. 이 기기에만 저장한다.
// 화면 코드는 이 객체만 부른다. 쿠키 차감은 ProgressRepository.spendCookies로 장부에 남긴다.
object RoomStore {
    private const val PREFS = "room_state"
    private const val KEY_OWNED = "owned"
    private const val KEY_LAST_VISITOR = "last_visitor"
    private const val KEY_PENDING_TOPIC = "pending_topic"
    private const val KEY_DECOR_OWNED = "decor_owned"
    private const val PLACED_PREFIX = "placed_"
    private const val KEY_BACKGROUND = "background"
    private const val SEL_PREFIX = "sel_"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun owned(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_OWNED, emptySet())?.toSet() ?: emptySet()

    /** 가구에서 지금 고른 스킨 id. 아직 안 고르면 null(기본 모습). */
    fun selected(context: Context, furniture: Furniture): String? =
        prefs(context).getString(SEL_PREFIX + furniture.name, null)

    fun select(context: Context, skin: Skin) {
        if (skin.id !in owned(context)) return
        prefs(context).edit().putString(SEL_PREFIX + skin.furniture.name, skin.id).apply()
    }

    /** 기본 모습으로 되돌린다. */
    fun clearSelected(context: Context, furniture: Furniture) {
        prefs(context).edit().remove(SEL_PREFIX + furniture.name).apply()
    }

    fun lastVisitor(context: Context): String? = prefs(context).getString(KEY_LAST_VISITOR, null)

    /** 처음 끝낸 실험이 있으면 방문할 주제를 잠시 기억해 둔다(실험 창을 닫은 뒤 실험실 화면이 꺼낸다). */
    fun queueVisit(context: Context, topic: RoomTopic) {
        prefs(context).edit().putString(KEY_PENDING_TOPIC, topic.name).apply()
    }

    /** 기억해 둔 방문 주제를 꺼내고 지운다. 없으면 null. */
    fun takeVisit(context: Context): Visit? {
        val p = prefs(context)
        val name = p.getString(KEY_PENDING_TOPIC, null) ?: return null
        p.edit().remove(KEY_PENDING_TOPIC).apply()
        val topic = runCatching { RoomTopic.valueOf(name) }.getOrNull() ?: return null
        return Visit(topic, visitFor(context, topic))
    }

    /** 실험을 끝냈을 때 방문할 마스코트를 고르고, 다음 번을 위해 기록한다. */
    fun visitFor(context: Context, topic: RoomTopic): RoomMascot {
        val visitor = pickVisitor(topic, lastVisitor(context)) { it.random() }
        prefs(context).edit().putString(KEY_LAST_VISITOR, visitor.id).apply()
        return visitor
    }

    /** 가구 위에 올려 둔 소품 id 목록(놓은 순서대로). */
    fun placed(context: Context, slot: Furniture): List<String> =
        prefs(context).getString(PLACED_PREFIX + slot.name, "").orEmpty().split(",").filter { it.isNotBlank() }.take(MAX_PER_SLOT)

    /** 가구 위에 소품을 올린다. 가구마다 MAX_PER_SLOT개까지. 올렸으면 true. */
    fun placeItem(context: Context, slot: Furniture, id: String): Boolean {
        val now = placed(context, slot)
        if (id in now || now.size >= MAX_PER_SLOT) return false
        prefs(context).edit().putString(PLACED_PREFIX + slot.name, (now + id).joinToString(",")).apply()
        return true
    }

    /** 가구 위에서 소품을 내린다. */
    fun unplaceItem(context: Context, slot: Furniture, id: String) {
        val now = placed(context, slot).filter { it != id }
        prefs(context).edit().putString(PLACED_PREFIX + slot.name, now.joinToString(",")).apply()
    }

    /** 고른 벽지 id(무료, 언제든 바꿈). 없으면 기본 하늘색 벽. */
    fun wallpaper(context: Context): String =
        prefs(context).getString("wallpaper", DEFAULT_WALLPAPER) ?: DEFAULT_WALLPAPER

    fun setWallpaper(context: Context, id: String) {
        prefs(context).edit().putString("wallpaper", id).apply()
    }

    /** 고른 배경 소품 id. 없으면 null(기본 벽). */
    fun background(context: Context): String? = prefs(context).getString(KEY_BACKGROUND, null)

    fun setBackground(context: Context, id: String?) {
        val edit = prefs(context).edit()
        if (id == null) edit.remove(KEY_BACKGROUND) else edit.putString(KEY_BACKGROUND, id)
        edit.apply()
    }

    /** 가진 소품 id 목록. */
    fun decorOwned(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_DECOR_OWNED, emptySet())?.toSet() ?: emptySet()

    /** 상점에서 소품을 산다. 쿠키를 장부에 음수로 남기고, 가진 소품 목록에 넣는다(방에 놓는 것은 다음 단계). */
    suspend fun buyDecor(
        context: Context,
        repo: ProgressRepository,
        decor: Decor,
        now: Long = System.currentTimeMillis()
    ): BuyResult {
        val cookies = repo.totalCookies().first()
        val result = buyItem(decor.id, decor.price, decorOwned(context), cookies)
        if (result is BuyResult.Bought) {
            repo.spendCookies(decor.price, reason = "room_decor", ref = decor.id, now = now)
            prefs(context).edit().putStringSet(KEY_DECOR_OWNED, decorOwned(context) + decor.id).apply()
        }
        return result
    }

    /** 쿠키를 내고 스킨을 산다. 살 수 있으면 장부에 음수로 남기고, 산 스킨을 바로 고른다. */
    suspend fun buy(
        context: Context,
        repo: ProgressRepository,
        skin: Skin,
        now: Long = System.currentTimeMillis()
    ): BuyResult {
        val cookies = repo.totalCookies().first()
        val result = buySkin(skin, owned(context), cookies)
        if (result is BuyResult.Bought) {
            repo.spendCookies(skin.price, reason = "room_skin", ref = skin.id, now = now)
            prefs(context).edit().putStringSet(KEY_OWNED, owned(context) + skin.id).apply()
            select(context, skin)
        }
        return result
    }
}
