import java.io.File;
import java.io.IOException;

public class ConverterFactory {
    public static  final XMLJSONConverterI createXMLJSONConverter(){
        return new MyXMLJSONConverter();
    }
}