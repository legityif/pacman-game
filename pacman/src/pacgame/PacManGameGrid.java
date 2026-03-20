// PacGrid.java
package src.pacgame;

import ch.aplu.jgamegrid.*;

public class PacManGameGrid
{
  private int nbHorzCells;
  private int nbVertCells;
  private int[][] mazeArray;

  public PacManGameGrid(int nbHorzCells, int nbVertCells)
  {
    this.nbHorzCells = nbHorzCells;
    this.nbVertCells = nbVertCells;
    mazeArray = new int[nbVertCells][nbHorzCells];
    String maze =
      "xxxxxxxxxxxxxxxxxxxx" + // 0
      "x....x....g...x....x" + // 1
      "xgxx.x.xxxxxx.x.xx.x" + // 2
      "x.x.......i.g....x.x" + // 3
      "x.x.xx.xx  xx.xx.x.x" + // 4
      "x......x    x......x" + // 5
      "x.x.xx.xxxxxx.xx.x.x" + // 6
      "x.x......gi......x.x" + // 7
      "xixx.x.xxxxxx.x.xx.x" + // 8
      "x...gx....g...x....x" + // 9
      "xxxxxxxxxxxxxxxxxxxx";// 10


    // Copy structure into integer array
    for (int i = 0; i < nbVertCells; i++)
    {
      for (int k = 0; k < nbHorzCells; k++) {
        int value = toInt(maze.charAt(nbHorzCells * i + k));
        mazeArray[i][k] = value;
      }
    }
  }

  public void clearGrid() {
    for (int i = 0; i < nbVertCells; i++) {
      for (int k = 0; k < nbHorzCells; k++) {
        mazeArray[i][k] = 2;
      }
    }
  }

  public void setCell(Location location, char c){
    mazeArray[location.y][location.x] = toInt(c);
  }
  public int getCell(Location location)
  {
    return mazeArray[location.y][location.x];
  }
  private int toInt(char c)
  {
    int res = -1;
    res = switch (c) {
      case 'x' -> 0;
      case '.' -> 1;
      case ' ' -> 2;
      case 'g' -> 3;
      case 'i' -> 4;
      case 'w' -> 5;
      case 'y' -> 6;
      case 'd' -> 7;
      case 'a' -> 8;
      case '5' -> 9;
      case 't' -> 10;
      case 'p' -> 11;
      default -> 2;
    };

    return res;
  }
}
