package com.example.data

import com.example.model.EditorialLookCatalog
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AspectRatioMode
import com.example.model.GuideMode
import com.example.model.LensHint
import com.example.model.NormalizedPoint
import com.example.model.PoseCategory
import com.example.model.PoseItem
import com.example.model.PoseStroke
import com.example.model.PoseVectorSpec
import com.example.model.SceneEnvironment
import com.example.model.ShotListPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.poseLensDataStore: DataStore<Preferences> by preferencesDataStore(name = "poselens_prefs")

data class PersistedSettings(
    val lastPoseId: String? = "pose_01",
    val favoritePoseIds: Set<String> = emptySet(),
    val recentPoseIds: List<String> = emptyList(),
    val aspectRatio: AspectRatioMode = AspectRatioMode.PORTRAIT_4_5,
    val guideMode: GuideMode = GuideMode.WIREFRAME,
    val coachingEnabled: Boolean = false,
    val selectedLookId: String = EditorialLookCatalog.NATURAL_COLOR,
    val lookIntensity: Float = 0.85f,
    val autoMatchLook: Boolean = false,
    val grainHalationEnabled: Boolean = false,
    val dualSaveEnabled: Boolean = false,
    val customPoses: List<PoseItem> = emptyList(),
    val customShotLists: List<ShotListPack> = emptyList()
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LAST_POSE_ID = stringPreferencesKey("last_pose_id")
        val FAVORITE_POSES = stringSetPreferencesKey("favorite_poses")
        val RECENT_POSES = stringPreferencesKey("recent_poses_csv")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val GUIDE_MODE = stringPreferencesKey("guide_mode")
        val COACHING_ENABLED = booleanPreferencesKey("coaching_enabled")
        val SELECTED_LOOK_ID = stringPreferencesKey("selected_look_id")
        val LOOK_INTENSITY = floatPreferencesKey("look_intensity")
        val AUTO_MATCH_LOOK = booleanPreferencesKey("auto_match_look")
        val GRAIN_HALATION = booleanPreferencesKey("grain_halation")
        val DUAL_SAVE = booleanPreferencesKey("dual_save")
        val CUSTOM_POSES_JSON = stringPreferencesKey("custom_poses_json")
        val CUSTOM_SHOT_LISTS_JSON = stringPreferencesKey("custom_shot_lists_json")
    }

    val settingsFlow: Flow<PersistedSettings> = context.poseLensDataStore.data.map { prefs ->
        val recentCsv = prefs[Keys.RECENT_POSES].orEmpty()
        val recents = if (recentCsv.isBlank()) emptyList() else recentCsv.split(",").filter { it.isNotBlank() }

        PersistedSettings(
            lastPoseId = prefs[Keys.LAST_POSE_ID] ?: "pose_01",
            favoritePoseIds = prefs[Keys.FAVORITE_POSES] ?: emptySet(),
            recentPoseIds = recents,
            aspectRatio = prefs[Keys.ASPECT_RATIO]?.let { name ->
                AspectRatioMode.entries.firstOrNull { it.name == name }
            } ?: AspectRatioMode.PORTRAIT_4_5,
            guideMode = prefs[Keys.GUIDE_MODE]?.let { name ->
                GuideMode.entries.firstOrNull { it.name == name }
            } ?: GuideMode.WIREFRAME,
            coachingEnabled = prefs[Keys.COACHING_ENABLED] ?: false,
            selectedLookId = prefs[Keys.SELECTED_LOOK_ID] ?: EditorialLookCatalog.NATURAL_COLOR,
            lookIntensity = prefs[Keys.LOOK_INTENSITY] ?: 0.85f,
            autoMatchLook = prefs[Keys.AUTO_MATCH_LOOK] ?: false,
            grainHalationEnabled = prefs[Keys.GRAIN_HALATION] ?: false,
            dualSaveEnabled = prefs[Keys.DUAL_SAVE] ?: false,
            customPoses = decodeCustomPoses(prefs[Keys.CUSTOM_POSES_JSON]),
            customShotLists = decodeCustomShotLists(prefs[Keys.CUSTOM_SHOT_LISTS_JSON])
        )
    }

    suspend fun saveLastPoseId(poseId: String?) {
        context.poseLensDataStore.edit { prefs ->
            prefs[Keys.LAST_POSE_ID] = poseId ?: ""
        }
    }

    suspend fun toggleFavorite(poseId: String) {
        context.poseLensDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_POSES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(poseId)) current.remove(poseId)
            prefs[Keys.FAVORITE_POSES] = current
        }
    }

    suspend fun recordRecentPose(poseId: String) {
        context.poseLensDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_POSES].orEmpty()
                .split(",")
                .filter { it.isNotBlank() && it != poseId }
                .toMutableList()
            current.add(0, poseId)
            prefs[Keys.RECENT_POSES] = current.take(12).joinToString(",")
        }
    }

    suspend fun updateCameraSetting(
        aspectRatio: AspectRatioMode? = null,
        guideMode: GuideMode? = null,
        coachingEnabled: Boolean? = null,
        selectedLookId: String? = null,
        lookIntensity: Float? = null,
        autoMatchLook: Boolean? = null,
        grainHalationEnabled: Boolean? = null,
        dualSaveEnabled: Boolean? = null
    ) {
        context.poseLensDataStore.edit { prefs ->
            aspectRatio?.let { prefs[Keys.ASPECT_RATIO] = it.name }
            guideMode?.let { prefs[Keys.GUIDE_MODE] = it.name }
            coachingEnabled?.let { prefs[Keys.COACHING_ENABLED] = it }
            selectedLookId?.let { prefs[Keys.SELECTED_LOOK_ID] = it }
            lookIntensity?.let { prefs[Keys.LOOK_INTENSITY] = it }
            autoMatchLook?.let { prefs[Keys.AUTO_MATCH_LOOK] = it }
            grainHalationEnabled?.let { prefs[Keys.GRAIN_HALATION] = it }
            dualSaveEnabled?.let { prefs[Keys.DUAL_SAVE] = it }
        }
    }

    suspend fun saveCustomPose(pose: PoseItem) {
        context.poseLensDataStore.edit { prefs ->
            val existing = decodeCustomPoses(prefs[Keys.CUSTOM_POSES_JSON]).toMutableList()
            existing.add(0, pose)
            prefs[Keys.CUSTOM_POSES_JSON] = encodeCustomPoses(existing.take(20))
        }
    }

    suspend fun saveCustomShotList(pack: ShotListPack) {
        context.poseLensDataStore.edit { prefs ->
            val existing = decodeCustomShotLists(prefs[Keys.CUSTOM_SHOT_LISTS_JSON]).toMutableList()
            existing.removeAll { it.id == pack.id }
            existing.add(0, pack)
            prefs[Keys.CUSTOM_SHOT_LISTS_JSON] = encodeCustomShotLists(existing.take(15))
        }
    }

    private fun encodeCustomPoses(poses: List<PoseItem>): String {
        val arr = JSONArray()
        poses.forEach { pose ->
            val obj = JSONObject().apply {
                put("id", pose.id)
                put("number", pose.number)
                put("title", pose.title)
                put("subjectCue", pose.subjectCue)
                put("photographerCue", pose.photographerCue)
                put("eyeLineY", pose.vectorSpec.eyeLineY.toDouble())
                put("cx", pose.vectorSpec.targetCenterX.toDouble())
                put("cy", pose.vectorSpec.targetCenterY.toDouble())
                put("bw", pose.vectorSpec.targetBoxWidth.toDouble())
                put("bh", pose.vectorSpec.targetBoxHeight.toDouble())
                val strokesArr = JSONArray()
                pose.vectorSpec.strokes.forEach { s ->
                    val sObj = JSONObject().apply {
                        put("closed", s.closed)
                        val ptsArr = JSONArray()
                        s.points.forEach { pt ->
                            ptsArr.put(JSONArray().put(pt.x.toDouble()).put(pt.y.toDouble()))
                        }
                        put("pts", ptsArr)
                    }
                    strokesArr.put(sObj)
                }
                put("strokes", strokesArr)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeCustomPoses(json: String?): List<PoseItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.getJSONObject(i)
                val strokesArr = obj.getJSONArray("strokes")
                val strokes = (0 until strokesArr.length()).map { si ->
                    val sObj = strokesArr.getJSONObject(si)
                    val ptsArr = sObj.getJSONArray("pts")
                    val pts = (0 until ptsArr.length()).map { pi ->
                        val pair = ptsArr.getJSONArray(pi)
                        NormalizedPoint(pair.getDouble(0).toFloat(), pair.getDouble(1).toFloat())
                    }
                    PoseStroke(points = pts, closed = sObj.optBoolean("closed", false))
                }
                val ghostPoly = if (strokes.size >= 2) {
                    strokes[0].points + strokes[1].points.reversed()
                } else emptyList()
                PoseItem(
                    id = obj.getString("id"),
                    number = obj.optInt("number", 100 + i),
                    title = obj.getString("title"),
                    category = PoseCategory.EDITORIAL,
                    subjectCue = obj.optString("subjectCue", "Match the custom contour silhouette naturally."),
                    photographerCue = obj.optString("photographerCue", "Align horizon and match framing scale."),
                    tags = listOf("custom", "reference", "extracted"),
                    vibe = "Minimal",
                    scenes = listOf(SceneEnvironment.WALL, SceneEnvironment.STREET),
                    recommendedLookId = "crisp_editorial",
                    lensHint = LensHint.NATURAL_1X,
                    creatorCredit = "Your Reference",
                    vectorSpec = PoseVectorSpec(
                        strokes = strokes,
                        ghostPolygons = if (ghostPoly.isNotEmpty()) listOf(ghostPoly) else emptyList(),
                        eyeLineY = obj.optDouble("eyeLineY", 0.28).toFloat(),
                        targetCenterX = obj.optDouble("cx", 0.5).toFloat(),
                        targetCenterY = obj.optDouble("cy", 0.54).toFloat(),
                        targetBoxWidth = obj.optDouble("bw", 0.42).toFloat(),
                        targetBoxHeight = obj.optDouble("bh", 0.64).toFloat()
                    ),
                    isCustom = true
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun encodeCustomShotLists(packs: List<ShotListPack>): String {
        val arr = JSONArray()
        packs.forEach { pack ->
            val obj = JSONObject().apply {
                put("id", pack.id)
                put("title", pack.title)
                put("subtitle", pack.subtitle)
                put("poseIds", JSONArray(pack.poseIds))
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodeCustomShotLists(json: String?): List<ShotListPack> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val idsArr = obj.getJSONArray("poseIds")
                val ids = (0 until idsArr.length()).map { idx -> idsArr.getString(idx) }
                ShotListPack(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    subtitle = obj.optString("subtitle", "${ids.size} poses"),
                    poseIds = ids,
                    isCustom = true
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }
}
