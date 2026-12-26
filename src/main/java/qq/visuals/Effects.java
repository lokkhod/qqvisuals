package qq.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import java.util.*;

public class Effects {
    public static final Deque<Long> clicks = new ArrayDeque<>();
    public static LivingEntity target;
    private static int targetTime, age;
    private static boolean wasGround, wasAttack, gaveVision;
    private static final List<double[]> circles = new ArrayList<>(); // x, y, z, возраст
    private static final Random random = new Random();

    private static void dust(World w, double x, double y, double z, float size) {
        w.addParticleClient(new DustParticleEffect(Config.rgb(), size), x, y, z, 0, 0, 0);
    }

    private static void steady(World w, double x, double y, double z, float size) {
        w.addParticleClient(new DustParticleEffect(Config.rgb(), size), true, true, x, y, z, 0, 0, 0);
    }

    private static void ring(World w, double x, double y, double z, double r, int n, float size) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            steady(w, x + Math.cos(a) * r, y, z + Math.sin(a) * r, size);
        }
    }

    public static void hit(PlayerEntity player, Entity e) {
        if (!(e instanceof LivingEntity living)) return;
        target = living;
        targetTime = 100;
        if (Feature.HIT_SOUND.on) playHit(player);
        if (Feature.HIT_PARTICLES.on)
            for (int i = 0; i < Feature.HIT_PARTICLES.get(0); i++)
                dust(e.getEntityWorld(), e.getParticleX(1), e.getRandomBodyY(), e.getParticleZ(1), 1f);
    }

    public static void playHit(PlayerEntity player) {
        Feature f = Feature.HIT_SOUND;
        var sound = switch ((int) f.get(0)) {
            case 1 -> SoundEvents.ENTITY_ARROW_HIT_PLAYER;
            case 2 -> SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
            case 3 -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
            case 4 -> SoundEvents.BLOCK_AMETHYST_BLOCK_HIT;
            default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
        };
        player.playSound(sound, f.get(1), f.get(2));
    }

    public static void tick(MinecraftClient mc) {
        var p = mc.player;
        var w = mc.world;
        if (p == null || w == null) { target = null; circles.clear(); gaveVision = false; return; }
        if (mc.isPaused()) return;
        age++;

        long now = System.currentTimeMillis();
        boolean attack = mc.options.attackKey.isPressed();
        if (attack && !wasAttack) clicks.add(now);
        wasAttack = attack;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        if (target != null && (--targetTime <= 0 || !target.isAlive())) target = null;

        if (Feature.JUMP_CIRCLES.on && wasGround && !p.isOnGround() && p.getVelocity().y > 0)
            circles.add(new double[]{p.getX(), p.lastY + 0.05, p.getZ(), 0});
        wasGround = p.isOnGround();
        circles.removeIf(c -> {
            c[3]++;
            ring(w, c[0], c[1], c[2], c[3] * Feature.JUMP_CIRCLES.get(0) / 9, 36, 0.6f);
            return c[3] > 9;
        });

        boolean third = !mc.options.getPerspective().isFirstPerson();
        double x = p.getX(), y = p.getY(), z = p.getZ(), top = y + p.getHeight();
        if (Feature.TRAILS.on && p.squaredDistanceTo(p.lastX, p.lastY, p.lastZ) > 0.01) dust(w, x, y + 0.2, z, Feature.TRAILS.get(0));
        if (third && Feature.CHINA_HAT.on) {
            Feature f = Feature.CHINA_HAT;
            for (int i = 0; i < 5; i++)
                ring(w, x, top + f.get(1) * (1 - i / 4.0) + 0.05, z, f.get(0) * (i + 0.2) / 4.2, 6 + i * 8, 0.6f);
        }
        if (third && Feature.NIMBUS.on) ring(w, x, top + Feature.NIMBUS.get(1), z, Feature.NIMBUS.get(0), 28, 0.6f);

        if (Feature.TARGET_ESP.on && target != null && p.canSee(target)) {
            double a = age * 0.35 * Feature.TARGET_ESP.get(0), r = target.getWidth() * 0.8;
            double ty = target.getY() + (Math.sin(age * 0.15) + 1) / 2 * target.getHeight();
            for (int i = 0; i < 3; i++) {
                double b = a + i * Math.PI * 2 / 3;
                dust(w, target.getX() + Math.cos(b) * r, ty, target.getZ() + Math.sin(b) * r, 0.7f);
            }
        }
        if (Feature.WORLD_PARTICLES.on) {
            Feature f = Feature.WORLD_PARTICLES;
            var type = switch ((int) f.get(0)) {
                case 1 -> ParticleTypes.SNOWFLAKE;
                case 2 -> ParticleTypes.SOUL_FIRE_FLAME;
                case 3 -> ParticleTypes.CHERRY_LEAVES;
                case 4 -> ParticleTypes.FIREFLY;
                default -> ParticleTypes.END_ROD;
            };
            double r = f.get(2);
            for (int i = 0; i < f.get(1); i++)
                w.addParticleClient(type, x + (random.nextDouble() * 2 - 1) * r, y + random.nextDouble() * 8,
                        z + (random.nextDouble() * 2 - 1) * r, 0, -0.02, 0);
        }

        if (Feature.FULLBRIGHT.on) {
            var cur = p.getStatusEffect(StatusEffects.NIGHT_VISION);
            if (cur == null || (gaveVision && cur.getDuration() < 300)) {
                p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                gaveVision = true;
            }
        } else if (gaveVision) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }
    }
}
