package com.game.penrose.mesh;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map.Entry;

import com.badlogic.gdx.math.Vector2;

public class QuickFindView implements Collection<Tile> {
    private final HashMap<Sector, HashSet<Tile>> set = new HashMap<>();
    private final float GRID_SIZE = 200;

    protected class Sector {
        protected final Integer[] position;

        protected Sector(float x, float y) {
            this.position = new Integer[] { (int) Math.floor(x / GRID_SIZE), (int) Math.floor(y / GRID_SIZE) };
        }

        @Override
        public int hashCode(){
            return Arrays.deepHashCode(position);
        }
    }

    @Override
    public boolean add(Tile tile) {
        Sector sector = getSectorKey(tile.getCenter());
        boolean result = false;

        if (set.containsKey(sector)) {
            result = set.get(sector).add(tile);
        } else {
            HashSet<Tile> subset = new HashSet<>();
            result = subset.add(tile);
            set.put(sector, subset);
        }

        return result;
    }

    private Sector getSectorKey(Vector2 pos) {
        // var sector = new Sector(pos.x, pos.y);
        // if(set.containsKey(sector))
        return new Sector(pos.x, pos.y);

    }

    @Override
    public int size() {
        int size = 0;
        for (var subset : set.entrySet()) {
            size += subset.getValue().size();
        }
        return size;
    }

    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public boolean contains(Object o) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'contains'");
    }

    @Override
    public Iterator<Tile> iterator() {

        var i = new Iterator<Tile>() {
            Iterator<Entry<Sector, HashSet<Tile>>> subsetIterator = set.entrySet().iterator();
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
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'remove'");
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'containsAll'");
    }

    @Override
    public boolean addAll(Collection<? extends Tile> c) {
        int initialSize = size();
        c.forEach((Tile o) -> {
            add(o);
        });
        return size() != initialSize;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'removeAll'");
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'retainAll'");
    }

    @Override
    public void clear() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'clear'");
    }
}
