package game.engine.monsters;

import game.engine.Board;
import game.engine.Constants;
import game.engine.Role;

public class Schemer extends Monster {
	
	public Schemer(String name, String description, Role role, int energy) {
		super(name, description, role, energy);
	}
	
	private int stealEnergyFrom(Monster target)
	{
		int amount=Math.min(Constants.SCHEMER_STEAL,target.getEnergy());
		target.alterEnergy(-amount);
		return amount;
	}
	
	public void executePowerupEffect(Monster opponentMonster)
	{
		int stolen=stealEnergyFrom(opponentMonster);
		
		for(int i=0;i<Board.getStationedMonsters().size();i++)
		{
			Monster monster=Board.getStationedMonsters().get(i);
			stolen = stolen + stealEnergyFrom(monster);			
		}
		this.alterEnergy(stolen);
	}
	public void setEnergy(int energy)
	{
		int change=energy-this.getEnergy();
		super.setEnergy(this.getEnergy()+change+10);
	}
	
	
}
