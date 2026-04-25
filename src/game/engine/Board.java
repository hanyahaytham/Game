package game.engine;

import java.util.ArrayList;
import java.util.Collections;

import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ContaminationSock;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.DoorCell;
import game.engine.cells.MonsterCell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.monsters.Monster;

public class Board {
	private Cell[][] boardCells;
	private static ArrayList<Monster> stationedMonsters; 
	private static ArrayList<Card> originalCards;
	public static ArrayList<Card> cards;
	
	public Board(ArrayList<Card> readCards) {
		this.boardCells = new Cell[Constants.BOARD_ROWS][Constants.BOARD_COLS];
		stationedMonsters = new ArrayList<Monster>();
		originalCards = readCards;
		cards = new ArrayList<Card>();
		setCardsByRarity();
		reloadCards();
	}
	
	public Cell[][] getBoardCells() {
		return boardCells;
	}
	
	public static ArrayList<Monster> getStationedMonsters() {
		return stationedMonsters;
	}
	
	public static void setStationedMonsters(ArrayList<Monster> stationedMonsters) {
		Board.stationedMonsters = stationedMonsters;
	}

	public static ArrayList<Card> getOriginalCards() {
		return originalCards;
	}
	
	public static ArrayList<Card> getCards() {
		return cards;
	}
	
	public static void setCards(ArrayList<Card> cards) {
		Board.cards = cards;
	}
	
	public static Card drawCard()
	{
		if(cards.isEmpty())
		{
			reloadCards();
		}
		return cards.remove(0);
	}
	
	public static void reloadCards()
	{
		cards=new ArrayList<>(originalCards);
		Collections.shuffle(cards);
	}
	
	private void setCardsByRarity()
	{
		ArrayList<Card> expanded=new ArrayList<>();
		
		for(int i=0;i<originalCards.size();i++)
		{
			Card c=originalCards.get(i);
			for(int j=0;j<c.getRarity();j++)
			{
				expanded.add(c);
			}
		}
		originalCards=expanded;
	}
	private int[] indexToRowCol(int index) 
	{
		int row = index / Constants.BOARD_COLS;
		int col = index % Constants.BOARD_COLS;
		if ( row % 2 == 1)
		{
			col = Constants.BOARD_COLS - 1 - col;
		}
		return new int [] { row , col};	
	}
	private Cell getCell(int index) {
		int [] pos = indexToRowCol(index);
		return boardCells[ pos[0]][pos [1]];
		
	}
	private void setCell(int index, Cell cell) 
	{
		int [] pos = indexToRowCol(index);
		boardCells[ pos[0]][pos [1]] = cell;
	}
	
	public void moveMonster(Monster currentMonster, int roll, Monster opponentMonster) throws InvalidMoveException
	{
		int oldPos=currentMonster.getPosition();
		
		currentMonster.move(roll);
		Cell cell=getCell(currentMonster.getPosition());
		cell.onLand(currentMonster, opponentMonster);
		
		if(currentMonster.getPosition()==opponentMonster.getPosition())
		{
			currentMonster.setPosition(oldPos);
			throw new InvalidMoveException();
		}
		if(currentMonster.isConfused())
		{
			currentMonster.decrementConfusion();
			opponentMonster.decrementConfusion();
		}
		
		
		updateMonsterPositions(currentMonster,opponentMonster);
	}
	public void initializeBoard(ArrayList<Cell> specialCells) 
	{
		for(int i = 0; i< Constants.BOARD_SIZE; i ++)
		{
			if (i % 2 == 0)
			{
				setCell(i,new Cell("Rest"));
			}
			else
			{
				setCell(i,new DoorCell("Door",Role.SCARER,0));
			}
		}
		
		ArrayList<DoorCell> doors=new ArrayList<>();
		ArrayList<ConveyorBelt> conveyors=new ArrayList<>();
		ArrayList<ContaminationSock> socks =new ArrayList<>();
		
		for(int i=0;i<specialCells.size();i++)
		{
			Cell c=specialCells.get(i);
			if(c instanceof DoorCell)
			{
				doors.add((DoorCell)c);
			}
			else if(c instanceof ConveyorBelt)
			{
				conveyors.add((ConveyorBelt)c);
			}
			else if(c instanceof ContaminationSock)
			{
				socks.add((ContaminationSock)c);
			}
		}
		
		int doorIndex=0;
		for(int i=1;i<Constants.BOARD_SIZE;i+=2)
		{
			if(doorIndex<doors.size())
			{
				setCell(i,doors.get(doorIndex));
				doorIndex++;
			}
			
		}
		for(int i=0;i<Constants.CONVEYOR_CELL_INDICES.length;i++)
		{
			setCell(Constants.CONVEYOR_CELL_INDICES[i],conveyors.get(i));
		}
		for(int i=0;i<Constants.SOCK_CELL_INDICES.length;i++)
		{
			setCell(Constants.SOCK_CELL_INDICES[i],socks.get(i));
		}
		for(int i=0;i<Constants.CARD_CELL_INDICES.length;i++)
		{
			setCell(Constants.CARD_CELL_INDICES[i],new CardCell("Card"));
		}
		for(int i=0;i<Constants.MONSTER_CELL_INDICES.length && i<stationedMonsters.size();i++)
		{
			Monster m=stationedMonsters.get(i);
			m.setPosition(Constants.MONSTER_CELL_INDICES[i]);
			setCell(Constants.MONSTER_CELL_INDICES[i],new MonsterCell(m.getName(),m));
		}
	
	}
		
		
	private void updateMonsterPositions(Monster player, Monster opponent)
	{
		for(int i=0;i<Constants.BOARD_ROWS;i++)
		{
			for(int j=0;j<Constants.BOARD_COLS;j++)
			{
				boardCells[i][j].setMonster(null);
			}
		}
		
		Cell playerCell=getCell(player.getPosition());
		playerCell.setMonster(player);
		
		Cell opponentCell=getCell(opponent.getPosition());
		opponentCell.setMonster(opponent);
	}
}
