package memory;

public class SharedMatrix {

    private volatile SharedVector[] vectors = {}; // underlying vectors

    public SharedMatrix() {
        // TODO: initialize empty matrix
        vectors = new SharedVector[0];
    }

    public SharedMatrix(double[][] matrix) {
        // TODO: construct matrix as row-major SharedVectors
        if (matrix == null) {
            this.vectors = new SharedVector[0];
            return;
        }
        this.vectors = new SharedVector[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            this.vectors[i] = new SharedVector(matrix[i], VectorOrientation.ROW_MAJOR);
        }
    }

    public void loadRowMajor(double[][] matrix) {
        // TODO: replace internal data with new row-major matrix
        if (matrix == null || matrix.length == 0) {
            this.vectors = new SharedVector[0];
            return;
        }
        SharedVector[] newVectors = new SharedVector[matrix.length];
        for (int i = 0; i < matrix.length; i++) {
            newVectors[i] = new SharedVector(matrix[i], VectorOrientation.ROW_MAJOR);
        }
        this.vectors = newVectors;
    }

    public void loadColumnMajor(double[][] matrix) {
        // TODO: replace internal data with new column-major matrix
        if (matrix == null || matrix.length == 0) {
            this.vectors = new SharedVector[0];
            return;
        }
        int rows = matrix.length;
        int columns = matrix[0].length;
        SharedVector[] newVectors = new SharedVector[columns];
        for (int j = 0; j < columns; j++) {
            double[] columnData = new double[rows];
            for (int i = 0; i < rows; i++) {
                columnData[i] = matrix[i][j];
            }
            newVectors[j] = new SharedVector(columnData, VectorOrientation.COLUMN_MAJOR);
        }
        this.vectors = newVectors;
    }

    public double[][] readRowMajor() {
        // TODO: return matrix contents as a row-major double[][]
        acquireAllVectorReadLocks(this.vectors);
        try{
            if (this.length() == 0) {
                return new double[0][0];
            }
            if (this.getOrientation() == VectorOrientation.ROW_MAJOR) {
                int rows = this.length();
                int columns = this.get(0).length();
                double[][] result = new double[rows][columns];
                for (int i = 0; i < rows; i++) {
                    SharedVector rowVec = this.get(i);
                    for (int j = 0; j < columns; j++) {
                      result[i][j] = rowVec.get(j);
                   }
                }
                return result;
            } 
            else { 
                int columns = this.length();
                int rows = this.get(0).length();
                double[][] result = new double[rows][columns];
                for (int j = 0; j < columns; j++) {
                    SharedVector colVec = this.get(j);
                    for (int i = 0; i < rows; i++) {
                        result[i][j] = colVec.get(i);
                    }
                }
                return result;
            }  
        }
        finally{
            releaseAllVectorReadLocks(this.vectors);
        }
    }

    public SharedVector get(int index) {
        // TODO: return vector at index
        if (this.length() <= index) {
            return null;
        }
        return this.vectors[index];
    }

    public int length() {
        // TODO: return number of stored vectors
        if(this.vectors == null)
            return 0;
        return this.vectors.length;
    }

    public VectorOrientation getOrientation() {
        // TODO: return orientation
        if(this.length() == 0)
            return null;
        else
            return this.vectors[0].getOrientation();
    }

    private void acquireAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: acquire read lock for each vector
        for(SharedVector vec : vecs)
            vec.readLock();
    }

    private void releaseAllVectorReadLocks(SharedVector[] vecs) {
        // TODO: release read locks
        for(SharedVector vec : vecs)
            vec.readUnlock();
    }

    private void acquireAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: acquire write lock for each vector
        for(SharedVector vec : vecs)
            vec.writeLock();
    }

    private void releaseAllVectorWriteLocks(SharedVector[] vecs) {
        // TODO: release write locks
        for(SharedVector vec : vecs)
            vec.writeUnlock();
    }
}
