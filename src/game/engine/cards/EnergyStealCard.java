package game.engine.cards;

import game.engine.interfaces.CanisterModifier;
import game.engine.monsters.Monster;

public class EnergyStealCard extends Card implements CanisterModifier {
	private int energy;

	public EnergyStealCard(String name, String description, int rarity, int energy) {
		super(name, description, rarity, true);
		this.energy = energy;
	}
	
	public int getEnergy() {
		return energy;
	}
	
	public void performAction(Monster player, Monster opponent)
	{
		int stolen=0;
		if(opponent.isShielded())
		{
			opponent.setShielded(false);
		}
		else
		{
			stolen=Math.min(energy,opponent.getEnergy());
			modifyCanisterEnergy(opponent,-stolen);
			modifyCanisterEnergy(player,stolen);
			
		}

	}
	
	public void modifyCanisterEnergy(Monster monster,int value)
	{
		monster.alterEnergy(value);
	}

	
}
