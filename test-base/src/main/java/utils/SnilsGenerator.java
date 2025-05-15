package utils;

public class SnilsGenerator {

    static private RandomSnils documentGenerator;

    public static RandomSnils documents(){
        if(documentGenerator == null){
            documentGenerator = new RandomSnils();
        }
        return documentGenerator;
    }
}
