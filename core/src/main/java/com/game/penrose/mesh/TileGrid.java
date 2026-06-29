package com.game.penrose.mesh;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.function.Predicate;

import com.badlogic.gdx.math.Vector2;

public class TileGrid implements Collection<Tile> {
    private final HashMap<Sector, HashSet<Tile>> table = new HashMap<>();
    private final float GRID_SIZE = 200;
    private int size = 0;

    protected class Sector {
        protected final Integer[] position;

        protected Sector(float x, float y) {
            this.position = new Integer[] {(int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE)};
        }

        protected Sector(int x, int y){
            this.position = new Integer[] {x,y};
        }

        @Override
        public int hashCode(){
            return Arrays.deepHashCode(position);
        }

        @Override
        public boolean equals(Object obj) {
            if(obj.getClass() != this.getClass()) return false;
            return super.equals(obj);
        }
    }

    public TileGrid(Collection<? extends Tile> c){
        addAll(c);
    }

    public TileGrid() {
    }

    @Override
    public boolean add(Tile tile) {
        Sector sector = getSectorKey(tile.getCenter());
        boolean result;

        if (table.containsKey(sector)) {
            result = table.get(sector).add(tile);
        } else {
            HashSet<Tile> subset = new HashSet<>();
            result = subset.add(tile);
            table.put(sector, subset);
        }

        if(result) size++;
        return result;
    }

    protected boolean addSubset(Sector sector, HashSet<Tile> subset){
        if(table.containsKey(sector)) return false;
        table.put(sector, subset);

        return true;
    }

    private Sector getSectorKey(Vector2 pos) {
        return new Sector(pos.x, pos.y);
    }

    public TileGrid getSearchSpace(Vector2 pos, int size){

        Sector centerSector = new Sector(pos.x, pos.y);
        int[] centerPos = new int[] {centerSector.position[0],centerSector.position[1]};
        TileGrid searchSpace = new TileGrid();

        for (int i = centerPos[0] - size; i <= centerPos[0] + size; i++) {
            for (int j = centerPos[1] + size; j <= centerPos[1] + size; j++) {
                var sector = new Sector(i, j);
                HashSet<Tile> subset = table.get(sector);
                if (subset != null) {
                    searchSpace.addSubset(sector,subset);
                }
            }
        }

        return searchSpace;
    }

    @Override
    public int size() {
        // int size = 0;
        // for (var subset : table.entrySet()) {
        //     size += subset.getValue().size();
        // }
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        if(o.getClass() != this.getClass()) return false;
        return table.get(getSectorKey(((Tile) o).getCenter())).contains(o);
    }

    @Override
    public Iterator<Tile> iterator() {

        var i = new Iterator<Tile>() {
            Iterator<Entry<Sector, HashSet<Tile>>> subsetIterator = table.entrySet().iterator();
            Iterator<Tile> tileIterator = null;

            @Override
            public boolean hasNext() {
                return subsetIterator.hasNext() || (tileIterator != null && tileIterator.hasNext());
            }

            @Override
            public Tile next() {
                if (tileIterator == null || !tileIterator.hasNext()) tileIterator = subsetIterator.next().getValue().iterator();
                return tileIterator.next();
            }

        };
        return i;
    }

    @Override
    public Object[] toArray() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toArray'");
    }

    @Override
    public <T> T[] toArray(T[] a) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toArray'");
    }

    @Override
    public boolean remove(Object o) {
        if(o.getClass() != this.getClass()) return false;
        if(table.get(getSectorKey(((Tile) o).getCenter())).remove(o)) {
            size--;
            return true;
        } return false;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'containsAll'");
    }

    @Override
    public final boolean addAll(Collection<? extends Tile> c) {
        int initialSize = size();
        c.forEach((Tile o) -> {
            add(o);
        });
        return size() != initialSize;
    }

    @Override
    @SuppressWarnings("")
    public boolean removeAll(Collection<?> c) {
        int initialSize = size;
        for (Object o : c) {
            remove(o);
        }
        return initialSize != size;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        int initialSize = size;
        removeIf((Tile t) -> {
            return !c.contains(t);
        });
        return initialSize != size;
    }

    @Override
    public void clear() {
        removeAll(this);
        table.clear();
        this.size = 0;
    }

    @Override
    public boolean removeIf(Predicate<? super Tile> filter) {
        return Collection.super.removeIf(filter);
    }
}
