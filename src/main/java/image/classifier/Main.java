package image.classifier;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import image.classifier.service.GUI;
import okhttp3.*;

import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;


public class Main {

    static String prompt = "A sneaker inspired by Starry Night by Van Gogh";
    static String path = System.getProperty("user.dir") + "\\image_bank\\";
    static String API_TOKEN = "qtNClIH7mDBJDTXuJGOKAqt0l8ObqJ35VRCB7wKqt0BROBGeLmMb7PEuDSWB";  // remplace par ton token
    public static void main(String[] args) throws Exception {

        new GUI();
    }

    public static String webServiceImageGenerator(String prompt) throws IOException {
        String jsonBody = "{"
                + "\"key\":\"" + API_TOKEN + "\","
                + "\"prompt\":\"" + prompt + "\","
                + "\"negative_prompt\":\"blurry, low quality\","
                + "\"width\":\"512\","
                + "\"height\":\"512\","
                + "\"samples\":\"1\","
                + "\"num_inference_steps\":\"30\","
                + "\"guidance_scale\":7.5"
                + "}";

        OkHttpClient client = new OkHttpClient().newBuilder()
                .build();
        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType,jsonBody);
        Request request = new Request.Builder()
                .url("https://modelslab.com/api/v6/realtime/text2img")
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .build();
        Response response = client.newCall(request).execute();

        if (response.code() != 200) {
            System.err.println("Erreur HTTP : " + response.code());
            System.err.println(response.body());
            return null;
        }

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body().string());

        if (!root.has("output") || !root.get("output").isArray()) {
            System.err.println("Image non générée ou format incorrect.");
            System.err.println(response.body());
            return null;
        }

        // 🔗 Télécharger l’image depuis l’URL fournie
        String imageUrl = root.get("output").get(0).asText();
        System.out.println("Image générée : " + imageUrl);

        return downloadImage(imageUrl, path + prompt+".png");
    }

    private static String downloadImage(String imageUrl, String destinationPath) throws IOException {
        OkHttpClient client = new OkHttpClient();

        Request request = new Request.Builder()
                .url(imageUrl)
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                ResponseBody body = response.body();
                if (body != null) {
                    saveImage(body.byteStream(), destinationPath);
                    System.out.println("Image downloaded successfully.");
                    return destinationPath;
                } else {
                    System.out.println("Empty response body.");
                }
            } else {
                System.out.println("Failed to download image: " + response.code());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    private static void saveImage(InputStream inputStream, String destinationPath){
        try (OutputStream outputStream = new FileOutputStream(destinationPath)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            System.out.println("✅ Image enregistrée sous 'generated_image.png'");

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}