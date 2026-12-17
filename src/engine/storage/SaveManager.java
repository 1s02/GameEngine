package engine.storage;

import java.util.Properties;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class SaveManager {
    private Properties data = new Properties();
    private String filePath;

    public SaveManager(String filePath){
        if(filePath == null || filePath.isBlank()){
            throw new IllegalArgumentException("Invalid save file path");
        }
        this.filePath = filePath;
    }

    public void setString(String key, String value){
        if(key != null && value != null){
            data.setProperty(key, value);
        }
    }

    public void setInt(String key, int value){
        setString(key, String.valueOf(value));
    }

    public void setDouble(String key, double value){
        setString(key, String.valueOf(value));
    }

    public void setBoolean(String key, boolean value){
        setString(key, String.valueOf(value));
    }

    public String getString(String key, String defaultValue){
        if(key == null) return defaultValue;
        return data.getProperty(key, defaultValue);
    }

    public int getInt(String key, int defaultValue){
        try {
            return Integer.parseInt(getString(key, ""));
        } catch(NumberFormatException e){
            return defaultValue;
        }
    }

    public double getDouble(String key, double defaultValue){
        try {
            double value = Double.parseDouble(getString(key, ""));
            return Double.isFinite(value) ? value : defaultValue;
        } catch(NumberFormatException e){
            return defaultValue;
        }
    }

    public boolean getBoolean(String key, boolean defaultValue){
        String value = getString(key, "");

        if(value.equalsIgnoreCase("true")) return true;
        if(value.equalsIgnoreCase("false")) return false;

        return defaultValue;
    }

    public boolean save(){
        try(FileOutputStream stream = new FileOutputStream(filePath)){
            data.store(stream, "Game Save Data");
            return true;
        } catch(IOException e){
            e.printStackTrace();
            return false;
        }
    }

    public boolean load(){
        if(!saveExists()) return false;
        Properties loadedData = new Properties();

        try(FileInputStream stream = new FileInputStream(filePath)){
            loadedData.load(stream);
        } catch(IOException | IllegalArgumentException e){
            e.printStackTrace();
            return false;
        }

        data = loadedData;
        return true;
    }

    public boolean hasKey(String key){
        return key != null && data.containsKey(key);
    }

    public void remove(String key){
        if(key != null) data.remove(key);
    }

    public void clear(){
        data.clear();
    }

    public boolean saveExists(){
        return new File(filePath).isFile();
    }

    public boolean deleteSave(){
        if(!saveExists()) return false;
        return new File(filePath).delete();
    }

    public String getFilePath(){
        return filePath;
    }
}
