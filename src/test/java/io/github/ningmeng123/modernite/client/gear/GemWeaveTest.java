package io.github.ningmeng123.modernite.client.gear;

import static org.junit.jupiter.api.Assertions.*;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

/** The reveal must meet both the chest layout and the live cloth without a positional jump. @author NingMeng123 */
final class GemWeaveTest {
    @Test void ribbonsStartOnTheMovingOutsideFaceOfTheCape() {
        Matrix4f body = new Matrix4f().translate(-1, 4, 2).rotateY(-.7F).scale(-.94F, -.94F, .94F);
        Matrix4f cloak = new Matrix4f().translate(0, -.04F, .195F).rotateY(.13F).rotateX(1.1F);
        Vector3f[] vertices = new Vector3f[8];
        for (int i = 0; i < vertices.length; i++) {
            Vector3f p = new Vector3f(i % 4 < 2 ? -.3125F : .3125F, i % 4 == 0 || i % 4 == 3 ? 0 : 1,
                    i < 4 ? .0625F : 0);
            vertices[i] = body.transformPosition(cloak.transformPosition(p));
        }
        var cape = CapeSurface.find(vertices, vertices.length, new Matrix4f(body).invertAffine());
        assertNotNull(cape);
        assertTrue(cape.pin().equals(cloak.transformPosition(new Vector3f(0, .135F, .0745F)), 1e-5F));
        RibbonPhysics[] cloth = {new RibbonPhysics(false), new RibbonPhysics(true)};
        GemWeave frame = new GemWeave(cloth, GemWeave.DURATION, 0);
        frame.fitToBack(body, body, true, true, cape);
        for (int lane = 0; lane < 2; lane++) {
            assertEquals(cape.pin(), frame.strand(lane, 0));
            for (int i = 1; i <= 6; i++) {
                Vector3f delta = frame.strand(lane, (float) i / RibbonPhysics.SEGMENTS).sub(cape.pin());
                assertTrue(delta.dot(cape.normal()) > 0, "The root must emerge outside the moving cape");
            }
        }
    }

    @Test void animatedTorsoPinsTheShouldersWithoutRotatingTheEntireTail() {
        RibbonPhysics[] cloth = {new RibbonPhysics(false), new RibbonPhysics(true)};
        for (int i = 0; i < 65; i++)
            for (var strip : cloth) strip.tick(0, 0, i * .26, 0, 1, i, false, false);
        // Crouch, lean and twist in the range measured on the FA+Player model.
        Matrix4f base = new Matrix4f().translate(2, -1, 4).rotateY(.8F).scale(-.9375F, -.9375F, .9375F);
        Matrix4f local = new Matrix4f().translate(-.04F, .19F, -.23F).rotateZYX(.07F, -.44F, .45F);
        Matrix4f body = new Matrix4f(base).mul(local);
        for (int outfit = 0; outfit < 4; outfit++) {
            boolean armor = (outfit & 1) != 0, cape = (outfit & 2) != 0;
            GemWeave frame = new GemWeave(cloth, GemWeave.DURATION, .5F);
            frame.fitToBack(base, body, armor, cape, null);
            assertEquals(frame.strand(0, 0), frame.strand(1, 0));
            for (int lane = 0; lane < 2; lane++) {
                var strip = cloth[lane];
                Vector3f pin = strip.sample(0, .5F, new Vector3f());
                assertEquals(.15F, pin.z, "Rendering must not change the simulation");
                assertEquals(0F, pin.x);
                pin.z = ((armor ? 3F : 2F) + (cape ? 1.55F : 0F)) / 16F;
                Vector3f previous = frame.strand(lane, 0);
                assertEquals(pin, previous);
                for (int i = 1; i <= RibbonPhysics.SEGMENTS; i++) {
                    Vector3f p = frame.strand(lane, (float) i / RibbonPhysics.SEGMENTS);
                    assertTrue(p.isFinite() && p.z > pin.z);
                    assertEquals(strip.link, p.distance(previous), 1e-5);
                    previous = p;
                }
                Vector3f tip = strip.sample(RibbonPhysics.SEGMENTS, .5F, new Vector3f());
                float rigidError = local.transformPosition(new Vector3f(tip)).distance(tip);
                assertTrue(local.transformPosition(previous).distance(tip) < .65F * rigidError);
            }
        }
    }

    @Test void highlightTravelsToTheTipWithoutFlashingAtTheLoopBoundary() {
        for (boolean silver : new boolean[]{false, true}) {
            float period = silver ? 33 : 29;
            float start = period * (silver ? .39F : 0);
            for (int i = 0; i <= GemWeave.STEPS; i++) {
                float u = (float) i / GemWeave.STEPS;
                float arrival = start + .92F * u * period;
                assertEquals(1, GemWeave.light(u, arrival, silver), 1e-5);
                assertEquals(0, GemWeave.light(u, arrival + period / 2, silver), 1e-5);
                assertEquals(GemWeave.light(u, period - .001F, silver),
                        GemWeave.light(u, period + .001F, silver), .001F);
                assertTrue(GemWeave.light(u, arrival + .15F * period, silver)
                        > GemWeave.light(u, arrival - .15F * period, silver));
            }
        }
    }

    @Test void cameraEndsInThePlayersChosenPerspectiveEvenAcrossYawWrap() {
        for (int view = 0; view < 3; view++) {
            boolean mirrored = view == 2;
            float previous = 179 + (mirrored ? 180 : 0);
            for (int i = 0; i <= GemWeave.DURATION * 4; i++) {
                float time = i * .25F;
                var shot = GemWeave.shot(time, -177, 179, -31, view != 0, mirrored);
                assertTrue(Math.abs(Math.IEEEremainder(shot.yaw() - previous, 360)) < 3);
                previous = shot.yaw();
                if (time == 0 || time == GemWeave.DURATION) {
                    assertEquals(0, shot.blend());
                    assertEquals(0, Math.IEEEremainder(shot.yaw() - 179 - (mirrored ? 180 : 0), 360), .001);
                    assertEquals(mirrored ? 31 : -31, shot.pitch());
                    assertEquals(view == 0 ? 0 : 4, shot.distance());
                }
                if (time == 45) {
                    assertTrue(shot.distance() > 2);
                    assertTrue(Math.abs(Math.IEEEremainder(shot.yaw() - 3, 360)) < 15);
                }
            }
        }
    }

    @Test void allStarsLeaveTheirOwnSocketAndJoinTwoBackMountedRibbons() {
        RibbonPhysics[] cloth = {new RibbonPhysics(false), new RibbonPhysics(true)};
        for (int i = 0; i < 25; i++) {
            int lane = i % 2;
            float u = (i / 2) / (12F - lane);
            Vector3f socket = new Vector3f((i % 5 - 2) * .0875F, .18F + i / 5 * .09375F, -.196F);
            Vector3f p = new Vector3f(socket);
            new GemWeave(cloth, 15, 0).star(p, lane, u);
            assertEquals(socket, p);
            new GemWeave(cloth, 36, 0).star(p, lane, u);
            assertTrue(p.y < socket.y && p.z < socket.z);
            var weave = new GemWeave(cloth, 58, 0);
            weave.star(p.set(socket), lane, u);
            assertEquals(weave.strand(lane, u), p);
            assertTrue(Math.hypot(p.x, p.z) > .8);
            assertTrue(weave.connect(u) > 0 && weave.dissolve(u) == 0);
        }
        GemWeave done = new GemWeave(cloth, 98, .5F);
        for (int i = 0; i <= RibbonPhysics.SEGMENTS; i++) {
            float u = (float) i / RibbonPhysics.SEGMENTS;
            for (int lane = 0; lane < 2; lane++) {
                Vector3f p = done.strand(lane, u);
                assertEquals(cloth[lane].sample(i, .5F, new Vector3f()), p);
                assertTrue(p.z >= .15F && (i == 0 ? p.x == 0 : lane == 0 ? p.x < 0 : p.x > 0));
            }
        }
    }

    @Test void runningTurnsJumpingAndTeleportRespectThePinAndLength() {
        RibbonPhysics cloth = new RibbonPhysics(false);
        Vector3f tip = new Vector3f();
        for (int i = 0; i < 100; i++) cloth.tick(0, 0, 0, 0, 1, i, false, false);
        float restY = cloth.sample(RibbonPhysics.SEGMENTS, 1, tip).y;
        for (int i = 1; i <= 40; i++) cloth.tick(0, 0, i * .28, 0, 1, 100 + i, false, false);
        cloth.sample(RibbonPhysics.SEGMENTS, 1, tip);
        assertTrue(tip.y < restY - .3F, "Running must lift the ribbon");
        assertTrue(tip.z > 1.4F);
        var running = new Vector3f(tip);
        cloth.tick(0, .4, 11.2, 52, 1, 141, false, false);
        assertEquals(running, cloth.sample(RibbonPhysics.SEGMENTS, 0, tip));
        cloth.sample(RibbonPhysics.SEGMENTS, 1, tip);
        assertTrue(tip.x < running.x - .15F && tip.y > running.y);
        for (int i = 0; i < 300; i++) {
            cloth.tick(0, Math.sin(.3 * i), 11.2 - .2 * i, i * 12, 1, i, i % 5 == 0, i > 200);
            var previous = cloth.sample(0, 1, new Vector3f());
            assertEquals(new Vector3f(0, RibbonPhysics.PIN_Y, .15F), previous);
            for (int j = 1; j <= RibbonPhysics.SEGMENTS; j++) {
                var next = cloth.sample(j, 1, new Vector3f());
                assertEquals(cloth.link, previous.distance(next), 1e-5);
                assertTrue(next.z >= .15F);
                previous = next;
            }
        }
        cloth.tick(-1000, 200, 500, 90, 1, 500, false, false);
        assertEquals(cloth.sample(RibbonPhysics.SEGMENTS, 1, tip), cloth.sample(RibbonPhysics.SEGMENTS, 0, new Vector3f()));
    }
}
