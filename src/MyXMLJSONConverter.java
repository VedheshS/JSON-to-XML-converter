import java.io.*;
import java.util.*;

public class MyXMLJSONConverter implements XMLJSONConverterI{
    @Override
    public void convertJSONtoXML(File json , File xml) throws IOException{
        StringBuilder jsb = new StringBuilder();
        try(BufferedReader br = new BufferedReader(new FileReader(json))){
            String line;
            while( (line = br.readLine()) != null){
                jsb.append(line.trim());
            }
        }
        String jsonstring = jsb.toString();

        String xmlstring;
        if(!jsonstring.startsWith("{") && !jsonstring.endsWith("}")){
            xmlstring = valueToXml(jsonstring,null);
        }else{
            xmlstring = jsontoXml(jsonstring,"object");
        }

        try(BufferedWriter bw=new BufferedWriter(new FileWriter(xml))){
            bw.write(xmlstring);
        }
    }

    public  String jsontoXml(String json, String root){
        StringBuilder xml = new StringBuilder();
        if(root != null && root != "") xml.append("<").append(root).append(">");

        json = json.trim();
        if(json.startsWith("{") || json.endsWith("}")){
            json = json.substring(1,json.length()-1);
        }

        List<String> pairs = split(json);

        for(String pair : pairs){
            String[] kv = pair.split(":",2);
            if(kv.length < 2) continue;
            String k= kv[0].trim().replace("^\"|\"$", "");

            String v = kv[1].trim();

            if(v.startsWith("{")){
                v=v.substring(1,v.length()-1);
                xml.append("<object name=").append(k).append(">");
                xml.append(jsontoXml(v,""));
                xml.append("</object>");
            }else if(v.startsWith("[")){
                v=v.substring(1,v.length()-1);
                xml.append("<array name=").append(k).append(">");
                List<String> arr = split(v);
                for(String s : arr){
                    xml.append(valueToXml(s.trim(),null));
                }
                xml.append("</array>");
            }else xml.append(valueToXml(v,k));
        }
        if(root != null && root != "")  xml.append("</").append(root).append(">");
        return xml.toString();
    }

    public String valueToXml(String val,String key){
        String tag;
        String clean = stripQuotes(val);
        if(val.equals("null")){
            if(key==null) return "<null/>";
            else return "<null name"+key+"/>";
        }
        else if(val.equals("true") || val.equals("false")){
            tag = "boolean";
        } else if (val.matches("-?\\d+(\\.\\d+)?")) {
            tag="number";
        }else tag = "string";
        StringBuilder sb= new StringBuilder();
        sb.append("<").append(tag);
        if(key != null) sb.append(" name=").append(key).append("");
        sb.append(">").append(clean).append("</").append(tag).append(">");
        return sb.toString();
    }

    List<String> split(String json){
        List<String> al = new ArrayList<>();
        int c = 0;
        StringBuilder sb = new StringBuilder();
        for(char ch : json.toCharArray()){
            if(ch == ',' && c == 0){
                al.add(sb.toString().trim());
                sb.setLength(0);
            }
            else{
                if(ch == '{' || ch =='[') c++;
                if(ch == '}' ||ch == ']') c--;
                sb.append(ch);
            }
        }
        if(sb.length()>0) al.add(sb.toString().trim());
        return al;
    }

    private String stripQuotes(String s) {
        return s.replaceAll("^\"|\"$", "");
    }
}