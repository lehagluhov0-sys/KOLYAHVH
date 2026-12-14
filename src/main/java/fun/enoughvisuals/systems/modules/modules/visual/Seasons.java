package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.ModeSetting;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.time.Month;
import java.time.ZonedDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Register(name = "Seasons", id = "seasons", description = "Сезонные листья, лепестки, искры и снег вокруг игрока", category = Category.VISUAL)
public final class Seasons extends Module {
    public final ModeSetting season = add(new ModeSetting(
            "Сезон", "season", "Выбрать оформление или календарный режим",
            "Авто", "Авто", "Весна", "Лето", "Осень", "Зима"
    ));
    public final SliderSetting density = add(new SliderSetting(
            "Плотность", "density", "Интенсивность сезонных частиц",
            0.65, 0.1, 1.0, 0.05
    ));
    public final SliderSetting radius = add(new SliderSetting(
            "Радиус", "radius", "Область появления частиц вокруг игрока",
            8.0, 3.0, 16.0, 1.0, "м"
    ));

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null || mc.player.age % 2 != 0) return;
        if (ThreadLocalRandom.current().nextFloat() > density.get().floatValue() * 0.35f) return;

        ParticleEffect particle = getParticle();
        double range = radius.get().doubleValue();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double x = mc.player.getX() + random.nextDouble(-range, range);
        double y = mc.player.getY() + random.nextDouble(1.0, 7.0);
        double z = mc.player.getZ() + random.nextDouble(-range, range);
        double vx = random.nextDouble(-0.025, 0.025);
        double vy = random.nextDouble(-0.025, -0.005);
        double vz = random.nextDouble(-0.025, 0.025);
        mc.world.addParticle(particle, x, y, z, vx, vy, vz);
    }

    private ParticleEffect getParticle() {
        String selected = season.get();
        if ("Авто".equals(selected)) {
            Month month = ZonedDateTime.now().getMonth();
            if (month == Month.DECEMBER || month == Month.JANUARY || month == Month.FEBRUARY) selected = "Зима";
            else if (month == Month.MARCH || month == Month.APRIL || month == Month.MAY) selected = "Весна";
            else if (month == Month.JUNE || month == Month.JULY || month == Month.AUGUST) selected = "Лето";
            else selected = "Осень";
        }
        return switch (selected) {
            case "Весна" -> ParticleTypes.CHERRY_LEAVES;
            case "Лето" -> ParticleTypes.END_ROD;
            case "Осень" -> ParticleTypes.FALLING_SPORE_BLOSSOM;
            default -> ParticleTypes.SNOWFLAKE;
        };
    }
}
