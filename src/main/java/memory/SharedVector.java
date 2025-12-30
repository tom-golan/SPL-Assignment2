package memory;

import java.util.concurrent.locks.ReadWriteLock;

public class SharedVector {

    private double[] vector;
    private VectorOrientation orientation;
    private ReadWriteLock lock = new java.util.concurrent.locks.ReentrantReadWriteLock();

    public SharedVector(double[] vector, VectorOrientation orientation) {
        // TODO: store vector data and its orientation
        this.vector = vector;
        this.orientation = orientation;
    }

    public double get(int index) {
        // TODO: return element at index (read-locked)
        return vector[index];
    }

    public int length() {
        // TODO: return vector length
        return this.vector.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return vector orientation
        return this.orientation;
    }

    public void writeLock() {
        // TODO: acquire write lock
        lock.writeLock().lock();
    }

    public void writeUnlock() {
        // TODO: release write lock
        lock.writeLock().unlock();
    }

    public void readLock() {
        // TODO: acquire read lock
        lock.readLock().lock();
    }

    public void readUnlock() {
        // TODO: release read lock
        lock.readLock().unlock();
    }

    public void transpose() {
        // TODO: transpose vector
        if(this.orientation == VectorOrientation.COLUMN_MAJOR)
            this.orientation = VectorOrientation.ROW_MAJOR;
        else
            this.orientation = VectorOrientation.COLUMN_MAJOR;
    }

    public void add(SharedVector other) {
        // TODO: add two vectors
        this.writeLock();
        other.readLock();
        try{
            if(other.length() != this.length() || orientation != other.orientation){
                throw new IllegalArgumentException("Vector dimensions do not match.");
            }
            for(int i = 0; i < this.length(); i++){
                this.vector[i] += other.vector[i];
        }
        } 
        finally{
            other.readUnlock();
            this.writeUnlock();
        } 
    }

    public void negate() {
        // TODO: negate vector
        this.writeLock();
        try {
            for(int i =0; i<vector.length;i++){
            vector[i] = -vector[i];
        }
        } finally {
            this.writeUnlock();
        }
    }

    public double dot(SharedVector other) {
        // TODO: compute dot product (row · column)
        this.readLock();
        other.readLock();
        try{
            if(other.length() != this.length() || orientation != VectorOrientation.ROW_MAJOR || other.orientation != VectorOrientation.COLUMN_MAJOR){
                throw new IllegalArgumentException("Vector dimensions do not match.");
            }
            double sum = 0;
            for(int i = 0; i < vector.length; i++){
                sum += this.vector[i]*other.vector[i];
            }
            return sum;
        } 
        finally{
            other.readUnlock();
            this.readUnlock();
        } 
    }

    public void vecMatMul(SharedMatrix matrix) {
        // TODO: compute row-vector × matrix
        this.writeLock();
        try{
            if (this.orientation != VectorOrientation.ROW_MAJOR) {
                throw new IllegalArgumentException("Vector not ROW_MAJOR.");
            }
            double[] result = new double[matrix.length()];
            for (int i = 0; i < matrix.length(); i++) {
                SharedVector column = matrix.get(i);
                result[i] = this.dot(column);
            }
            this.vector = result;
        }
        finally{
            this.writeUnlock(); 
        }
    }
}
