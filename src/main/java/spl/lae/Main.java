package spl.lae;
import java.io.IOException;

import parser.*;

public class Main {
    public static void main(String[] args) throws IOException {
      // TODO: main
      InputParser parser = new InputParser();
      try{
        ComputationNode root = parser.parse(args[1]);
        LinearAlgebraEngine engine = new LinearAlgebraEngine(Integer.parseInt(args[0]));
        ComputationNode result = engine.run(root);
        OutputWriter.write(result.getMatrix(), args[2]);
        System.out.println(engine.getWorkerReport());
      }
      catch (Exception e){
        OutputWriter.write(e.getMessage(), args[2]);
      }
    }
}