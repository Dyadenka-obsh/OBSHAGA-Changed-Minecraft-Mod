package net.ltxprogrammer.changed.entity;

import javax.annotation.Nullable;
import net.ltxprogrammer.changed.ability.tree.AbilityTreeInstance;
import net.ltxprogrammer.changed.entity.variant.TransfurVariantInstance;
import net.ltxprogrammer.changed.util.CameraUtil;

public interface PlayerDataExtension extends LivingEntityDataExtension {
    @Nullable
    TransfurVariantInstance<?> getTransfurVariant();

    void setTransfurVariant(@Nullable TransfurVariantInstance<?> variant);

    default boolean isTransfurred() {
        return this.getTransfurVariant() != null;
    }

    float getTransfurProgress();

    void setTransfurProgress(float progress);

    CameraUtil.TugData getTugData();

    void setTugData(CameraUtil.TugData tugData);

    int getPaleExposure();

    void setPaleExposure(int exposure);

    @Nullable
    PlayerMoverInstance<?> getPlayerMover();

    void setPlayerMover(@Nullable PlayerMoverInstance<?> mover);

    default void setPlayerMoverType(@Nullable PlayerMover<?> moverType) {
        PlayerMoverInstance<?> existingMover = this.getPlayerMover();
        if (moverType == null) {
            this.setPlayerMover(null);
        } else if (existingMover == null || !existingMover.is(moverType)) {
            this.setPlayerMover(moverType.createInstance());
        }
    }

    default boolean isPlayerMover(@Nullable PlayerMover<?> moverType) {
        PlayerMoverInstance<?> existingMover = this.getPlayerMover();
        if (moverType == null && existingMover == null) {
            return true;
        }
        return existingMover != null && existingMover.is(moverType);
    }

    BasicPlayerInfo getBasicPlayerInfo();

    void setBasicPlayerInfo(BasicPlayerInfo info);

    AbilityTreeInstance getAbilityTree();

    default void setFoodEfficiency(float efficiency) {
    }
}
