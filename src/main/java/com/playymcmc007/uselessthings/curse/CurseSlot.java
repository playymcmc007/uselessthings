package com.playymcmc007.uselessthings.curse;

/**
 * 一枚矛盾之咒在饰品栏中的确切位置。
 * <p>
 * 用途：死亡复活时把诅咒放回<b>原来佩戴的那个槽</b>，而不是随手找个空位戴上。
 *
 * @param identifier 槽位类型标识，例如 "charm" / "ring" / "curio"
 * @param index      该类型下的槽位序号
 */
public record CurseSlot(String identifier, int index) {
}
