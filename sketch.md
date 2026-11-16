### Exemple de Board
Les mur sont ancré au coin superieur gauche
Selon leurs orientation ils vont de deux cases vers la droite ou vers le bas



Exemple avec un mur Horizontal en x: 0, y: 1 et un mur Vertical en x: 2, y: 0
```text

    #########   ######### V #########
    #   0   #   #   1   # V #   2   #
    #   0   #   #   0   # V #   0   #
    #########   ######### V #########
    H H H H H H H H H H H V
    #########   ######### V #########
    #   0   #   #   1   # V #   2   #
    #   1   #   #   1   # V #   1   #
    #########   ######### V #########
       
    #########   #########   #########
    #   0   #   #   1   #   #   2   #
    #   2   #   #   2   #   #   2   #
    #########   #########   #########
```

methode de board
```java

boolean hasVerticalWall(int x, int y){
    if(isInsideBoard(x, y)){
        Slot slot = this.getSlot(x, y);
        return (!slot.hasWall) && (slot.getWallOrientation() == Orientation.Vertical);
    }
}

boolean hasHorizontalWall(int x, int y){
    if(isInsideBoard(x, y)){
        Slot slot = this.getSlot(x, y);
        return (!slot.hasWall) && (slot.getWallOrientatio == Orientation.Vertical);
    }
}


boolean isInsideBoard(int x, int y){
    return (x >= 0 && y >= 0) && (x < this.getBoardWidth() && y < this.getBoardHeight())
}

boolean canMoveLeft(int x, int y) {
    // x et y position de départ
    boolean blockedBySlot1 = false;
    boolean blockedBySlot2 = false;
    
    
    if(!isInsideBoard(x, y) || !isInsideBoard(x,y-1))return false;
    return !hasVerticalWall(x, y) && !hasVerticalWall(x, y - 1);
}
```

pareil pour canMoveRight mais avec
```java
    Slot slot1 = this.getSlot(x + 1, y);
    Slot slot2 = this.getSlot(x + 1, y -1);
```

et pareil pour canMoveUp et canMoveDown mais avec respectivement
```java
    //Up
    Slot slot1 = this.getSlot(x, y);
    Slot slot2 = this.getSlot(x-1, y);
    
    //Down
    Slot slot1 = this.getSlot(x, y - 1);
    Slot slot2 = this.getSlot(x - 1, y - 1);
```