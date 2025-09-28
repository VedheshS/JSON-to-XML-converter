import java.io.File;

public class Main {
    public static void main(String[] args) {
        try {
            XMLJSONConverterI converter = ConverterFactory.createXMLJSONConverter();
            File inpath =  new File("input.json");
            File outpath = new File("output.xml");
            converter.convertJSONtoXML(inpath,outpath);
            System.out.println("✅ Conversion done! Check output.xml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}