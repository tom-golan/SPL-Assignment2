package spl.lae;

import parser.*;
import memory.*;
import scheduling.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class LinearAlgebraEngine {

    private SharedMatrix leftMatrix = new SharedMatrix();
    private SharedMatrix rightMatrix = new SharedMatrix();
    private TiredExecutor executor;

    public LinearAlgebraEngine(int numThreads) {
        // TODO: create executor with given thread count
        this.executor = new TiredExecutor(numThreads);
    }

    public ComputationNode run(ComputationNode computationRoot) {
        // TODO: resolve computation tree step by step until final matrix is produced
        try{
            computationRoot.associativeNesting();
            while(computationRoot.getNodeType() != ComputationNodeType.MATRIX){    
                ComputationNode currentOperationNode = computationRoot.findResolvable();
                List<ComputationNode> children = currentOperationNode.getChildren();
                if(children == null || children.size() == 0)
                    throw new IllegalArgumentException("Operation node " + currentOperationNode + " has no operands.");
                for(ComputationNode child : children){
                    if(child.getChildren() != null && child.getChildren().size() != 0)
                        throw new IllegalArgumentException("Tree contains a matrix with child.");
                }
                loadAndCompute(currentOperationNode);
            }
            if(computationRoot.getChildren() != null && computationRoot.getChildren().size()!=0)
                throw new IllegalArgumentException("Root is a matrix with children.");
            return computationRoot;
        }
        finally{
            try{
                this.executor.shutdown();
            }
            catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        }
    }

    public void loadAndCompute(ComputationNode node) {
        // TODO: load operand matrices
        // TODO: create compute tasks & submit tasks to executor
        this.leftMatrix.loadRowMajor((node.getChildren().getFirst().getMatrix()));
        this.rightMatrix.loadRowMajor((node.getChildren().getLast().getMatrix()));
        ComputationNodeType operation = node.getNodeType(); 
        List<Runnable> runnables;
        if(operation == ComputationNodeType.ADD)
            runnables = createAddTasks();
        else if(operation == ComputationNodeType.MULTIPLY)
            runnables = createMultiplyTasks();
        else if(operation == ComputationNodeType.NEGATE)
            runnables = createNegateTasks();
        else //if(operation == ComputationNodeType.TRANSPOSE)
            runnables = createTransposeTasks();
        executor.submitAll(runnables);
        node.resolve(leftMatrix.readRowMajor());
    }

    public List<Runnable> createAddTasks() {
        // TODO: return tasks that perform row-wise addition
        List<Runnable> runnables = new ArrayList<>();
        int numOfLines = leftMatrix.length();
        for(int i = 0; i<numOfLines; i++){
            SharedVector vec1 = leftMatrix.get(i);
            SharedVector vec2 = rightMatrix.get(i);
            Runnable curr = () -> {
                vec1.add(vec2);
            };
            runnables.add(curr);
        }
        return runnables;
    }

    public List<Runnable> createMultiplyTasks() {
        // TODO: return tasks that perform row × matrix multiplication
        if(leftMatrix.getOrientation() != VectorOrientation.ROW_MAJOR){
            double[][] matrix = leftMatrix.readRowMajor();
            leftMatrix.loadRowMajor(matrix);
        }
        if(rightMatrix.getOrientation() != VectorOrientation.COLUMN_MAJOR){
            double[][] matrix = rightMatrix.readRowMajor();
            rightMatrix.loadColumnMajor(matrix);
        }
        List<Runnable> runnables = new ArrayList<>();
        for(int i =0; i<leftMatrix.length(); i++){
            SharedVector vec = leftMatrix.get(i);
            Runnable curr = () -> {
                vec.vecMatMul(rightMatrix);
            };
            runnables.add(curr);
        }
        return runnables;
    }

    public List<Runnable> createNegateTasks() {
        // TODO: return tasks that negate rows
        List<Runnable> runnables = new ArrayList<>();
        int numOfLines = leftMatrix.length();
        for(int i = 0; i<numOfLines; i++){
            SharedVector vec = leftMatrix.get(i);
            Runnable curr = () -> {
                vec.negate();
            };
            runnables.add(curr);
        }
        return runnables;
    }

    public List<Runnable> createTransposeTasks() {
        // TODO: return tasks that transpose rows
        List<Runnable> runnables = new ArrayList<>();
        int numOfLines = leftMatrix.length();
        for(int i = 0; i<numOfLines; i++){
            SharedVector vec = leftMatrix.get(i);
            Runnable curr = () -> {
                vec.transpose();
            };
            runnables.add(curr);
        }
        return runnables;
    }

    public String getWorkerReport() {
        // TODO: return summary of worker activity
        return executor.getWorkerReport();
    }
}
