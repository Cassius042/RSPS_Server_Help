package com.zenyte.plugins.object;

import com.zenyte.game.content.achievementdiary.diaries.WildernessDiary;
import com.zenyte.game.content.skills.runecrafting.Runecrafting;
import com.zenyte.game.world.entity.player.Player;
import com.zenyte.game.world.object.ObjectAction;
import com.zenyte.game.world.object.WorldObject;
import com.zenyte.plugins.renewednpc.MonkOfEntrana;

import java.util.ArrayList;

/**
 * @author Tommeh | 30 jul. 2018 | 11:24:49
 * @author Jire
 */
public final class AbyssRuinsEntranceObject implements ObjectAction {

	@Override
	public void handleObjectAction(Player player, WorldObject object, String name, int optionId, String option) {
		final Runecrafting rune = Runecrafting.getRuneByAbyssEntrance(object.getId());
		switch (rune) {
			case BLOOD_RUNE_REAL:
			case BLOOD_RUNE: {
				if (option.equalsIgnoreCase("Exit-through")) {
					player.setLocation(Runecrafting.BLOOD_RUNE_REAL.getPortalCoords());
				} else {
					player.setLocation(Runecrafting.BLOOD_RUNE.getPortalCoords());
				}
				return;
			}
			case LAW_RUNE: {
				if (!MonkOfEntrana.isAllowed(player)) {
					player.sendMessage("The power of Saradomin prevents you from taking armour or weaponry to Entrana.");
					return;
				}
				break;
			}
			case CHAOS_RUNE: {
				player.getAchievementDiaries().update(WildernessDiary.ENTER_CHAOS_RUNECRAFTING_TEMPLE);
				break;
			}
		}
		player.setLocation(rune.getPortalCoords());
	}

	@Override
	public Object[] getObjects() {
		final ArrayList<Integer> list = new ArrayList<>();
		for (final Runecrafting r : Runecrafting.VALUES) {
			if (r.getAbyssEntranceId() == -1) {
				continue;
			}
			list.add(r.getAbyssEntranceId());
		}
		return list.toArray(new Object[0]);
	}

}
