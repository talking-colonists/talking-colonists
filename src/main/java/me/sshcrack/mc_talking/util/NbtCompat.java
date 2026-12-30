package me.sshcrack.mc_talking.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.UUID;
/*? if >=26 {*/
/*import net.minecraft.core.UUIDUtil;
*//*?}*/

/**
 * Reads NBT the same way on every supported Minecraft version: a missing or mistyped value gives the
 * empty value (0, false, "", an empty tag). Newer versions return optionals from the plain getters.
 */
public final class NbtCompat {
    private NbtCompat() {
    }

    public static String getString(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getStringOr(key, "");
        *//*?} else {*/
        return tag.getString(key);
        /*?}*/
    }

    public static int getInt(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getIntOr(key, 0);
        *//*?} else {*/
        return tag.getInt(key);
        /*?}*/
    }

    public static long getLong(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getLongOr(key, 0L);
        *//*?} else {*/
        return tag.getLong(key);
        /*?}*/
    }

    public static float getFloat(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getFloatOr(key, 0F);
        *//*?} else {*/
        return tag.getFloat(key);
        /*?}*/
    }

    public static boolean getBoolean(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getBooleanOr(key, false);
        *//*?} else {*/
        return tag.getBoolean(key);
        /*?}*/
    }

    public static CompoundTag getCompound(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getCompoundOrEmpty(key);
        *//*?} else {*/
        return tag.getCompound(key);
        /*?}*/
    }

    /** The list under {@code key}, or an empty one when it is missing or not a list of strings. */
    public static ListTag getStringList(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getListOrEmpty(key);
        *//*?} else {*/
        return tag.getList(key, Tag.TAG_STRING);
        /*?}*/
    }

    /** The list under {@code key}, or an empty one when it is missing or not a list of compounds. */
    public static ListTag getCompoundList(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.getListOrEmpty(key);
        *//*?} else {*/
        return tag.getList(key, Tag.TAG_COMPOUND);
        /*?}*/
    }

    public static String getString(ListTag list, int index) {
        /*? if >=26 {*/
        /*return list.getStringOr(index, "");
        *//*?} else {*/
        return list.getString(index);
        /*?}*/
    }

    public static CompoundTag getCompound(ListTag list, int index) {
        /*? if >=26 {*/
        /*return list.getCompoundOrEmpty(index);
        *//*?} else {*/
        return list.getCompound(index);
        /*?}*/
    }

    public static boolean containsList(CompoundTag tag, String key) {
        /*? if >=26 {*/
        /*return tag.get(key) instanceof ListTag;
        *//*?} else {*/
        return tag.contains(key, Tag.TAG_LIST);
        /*?}*/
    }

    public static void putUuid(CompoundTag tag, String key, UUID value) {
        /*? if >=26 {*/
        /*tag.store(key, UUIDUtil.CODEC, value);
        *//*?} else {*/
        tag.putUUID(key, value);
        /*?}*/
    }
}
