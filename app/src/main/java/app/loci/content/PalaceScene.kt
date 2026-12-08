package app.loci.content

import androidx.annotation.MainThread
import app.loci.model.Gender
import app.loci.model.Lang
import app.loci.model.StationPose
import app.loci.ui.Palette
import com.pico.spatial.core.container.SpatialViewContent
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3

/** What a station should look like right now. */
data class StationLook(val gender: Gender?, val current: Boolean, val graded: Boolean?)

/**
 * The 3D part of the palace: for every station a marker (sphere for masculine or neutral
 * words, cube for feminine words), a thin stem down to the floor, and a card holder that
 * carries the word card attachment. Breadcrumb dots join the stations into a path.
 *
 * All entity calls happen on the main thread (SpatialView initial / update).
 */
class PalaceScene(private val stationCount: Int, private val crumbCount: Int) {
    private class Station(
        val root: Entity,
        val sphere: Entity,
        val cube: Entity,
        val stem: Entity,
        val cardHolder: Entity,
    )

    private val stations = mutableListOf<Station>()
    private val crumbs = mutableListOf<Entity>()
    private var built = false

    val isBuilt: Boolean
        get() = built

    @MainThread
    fun build(content: SpatialViewContent) {
        if (built) return
        val sphereMesh = MeshResource.createSphere(MARKER_RADIUS)
        val cubeMesh = MeshResource.createBox(Vector3(MARKER_RADIUS * 1.7f), cornerRadius = 0.006f)
        val stemMesh = MeshResource.createCylinder(1f, STEM_RADIUS)
        val crumbMesh = MeshResource.createSphere(CRUMB_RADIUS)
        val stemMaterial = unlit(Color4(0.85f, 0.88f, 0.95f, 1f))
        val crumbMaterial = unlit(Color4(0.95f, 0.95f, 1f, 1f))

        repeat(stationCount) { i ->
            val color = Palette.color4(i)
            val root = Entity().apply { setName("station-$i") }
            val sphere = ModelEntity(sphereMesh, unlit(color)).apply { setName("marker-sphere-$i") }
            val cube = ModelEntity(cubeMesh, unlit(color)).apply { setName("marker-cube-$i") }
            val stem = ModelEntity(stemMesh, stemMaterial).apply { setName("stem-$i") }
            val cardHolder = Entity().apply { setName("card-holder-$i") }
            cardHolder.transform()?.setPosition(Vector3(0f, CARD_LIFT, 0f))
            root.addChild(sphere)
            root.addChild(cube)
            root.addChild(stem)
            root.addChild(cardHolder)
            content.addEntity(root)
            stations += Station(root, sphere, cube, stem, cardHolder)
        }
        repeat(crumbCount) { i ->
            val crumb = ModelEntity(crumbMesh, crumbMaterial).apply { setName("crumb-$i") }
            content.addEntity(crumb)
            crumbs += crumb
        }
        built = true
    }

    /** Hangs a card attachment on station [i]; the card then follows the station. */
    @MainThread
    fun attachCard(i: Int, card: Entity) {
        val holder = stations.getOrNull(i)?.cardHolder ?: return
        if (card.getParent() != holder) holder.addChild(card)
        card.transform()?.apply {
            setPosition(Vector3(0f, 0f, 0f))
            setScaleVector(Vector3(CARD_SCALE))
        }
    }

    /** Moves every station and breadcrumb to its pose and updates the markers. */
    @MainThread
    fun place(poses: List<StationPose>, crumbPoses: List<StationPose>, looks: List<StationLook>) {
        stations.forEachIndexed { i, s ->
            val pose = poses.getOrNull(i) ?: return@forEachIndexed
            val look = looks.getOrNull(i) ?: StationLook(null, current = false, graded = null)
            s.root.transform()?.apply {
                setPosition(Vector3(pose.x, pose.y, pose.z))
                setEulerAngles(EulerAngles(pitch = 0f, yaw = pose.yawDeg, roll = 0f))
            }
            val feminine = look.gender == Gender.FEMININE
            s.sphere.enabled = !feminine
            s.cube.enabled = feminine
            val scale = if (look.current) CURRENT_SCALE else 1f
            s.sphere.transform()?.setScaleVector(Vector3(scale))
            s.cube.transform()?.apply {
                setScaleVector(Vector3(scale))
                setEulerAngles(EulerAngles(pitch = 0f, yaw = 45f, roll = 0f))
            }
            // The stem runs from the floor (y = 0 in stage space) to just under the marker.
            val stemHeight = (pose.y - MARKER_RADIUS).coerceAtLeast(0.01f)
            s.stem.transform()?.apply {
                setScaleVector(Vector3(1f, stemHeight, 1f))
                setPosition(Vector3(0f, -MARKER_RADIUS - stemHeight / 2f, 0f))
            }
        }
        crumbs.forEachIndexed { i, crumb ->
            val p = crumbPoses.getOrNull(i)
            crumb.enabled = p != null
            if (p != null) crumb.transform()?.setPosition(Vector3(p.x, p.y, p.z))
        }
    }

    @MainThread
    fun destroy() {
        stations.forEach { it.root.destroy(true) }
        crumbs.forEach { it.destroy(true) }
        stations.clear()
        crumbs.clear()
        built = false
    }

    private fun unlit(color: Color4): UnlitMaterial = UnlitMaterial.create().apply { setBaseColor(color) }

    private fun Entity.transform(): TransformComponent? = components[TransformComponent::class.java]

    companion object {
        const val MARKER_RADIUS = 0.05f
        const val STEM_RADIUS = 0.004f
        const val CRUMB_RADIUS = 0.012f
        const val CURRENT_SCALE = 1.5f

        /** Cards are laid out in dp; this makes them readable from a couple of meters away. */
        const val CARD_SCALE = 1.8f

        /** Height of the card's center above the marker, meters. */
        const val CARD_LIFT = 0.30f

        /** Markers encode French gender only; other targets always get spheres. */
        fun genderShown(target: Lang, gender: Gender): Gender? = if (target == Lang.FR) gender else null
    }
}
