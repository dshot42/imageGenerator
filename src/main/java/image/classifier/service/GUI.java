
package image.classifier.service;

import image.classifier.Main;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;

public class GUI extends JFrame {
    private final JLabel imageLabel;

    public GUI() {
        setTitle("Java AI Image Generator");
        setSize(600, 500);
        setLayout(new BorderLayout());


        imageLabel = new JLabel("", SwingConstants.CENTER);
        JTextField inputRequest = new JTextField("Enter your request ( Exemple: A print of Rio inspired by Starry Night by Van Gogh )");
        inputRequest.setBounds(10, 10, 570, 30);


        JButton submitButton = new JButton("submit Image Request");
        submitButton.setBounds(150, 50, 300, 30);
        submitButton.addActionListener(e -> importImage(inputRequest.getText()));

        add(inputRequest);
        add(submitButton);
        add(imageLabel, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        // Initialize the classifier with your model path


    }

    private void importImage(String prompt) {


        try {
            String imageStream = Main.webServiceImageGenerator(prompt);
            if (imageStream == null) {
                JOptionPane.showMessageDialog(this, "Failed to generate image.");
                throw new Exception("imageStream == NULL");
            }
            File file = new File(imageStream);
            BufferedImage img = ImageIO.read(file);
            System.out.println(img.toString());

            int width = img.getWidth();
            int height = img.getHeight();

            float ratioXY = (float) width / height;
            if (width > height) {
                width = 300;
                height = Math.round(width / ratioXY) - 1;

            } else {
                height = 300;
                width = Math.round(height * ratioXY) - 1;
            }

            imageLabel.setIcon(new ImageIcon(img.getScaledInstance(width, height, Image.SCALE_SMOOTH)));


        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load or classify image. "+ex);
        }
    }


    // Dummy preprocess method (you must implement based on model requirements)
    private float[] preprocessImage(BufferedImage image) {
        // Example: resize, normalize pixels, flatten etc.
        // Here just return dummy array
        int inputSize = 224 * 224 * 3; // Example for MobileNet
        return new float[inputSize];
    }

    private int getTopPredictionIndex(float[] predictions) {
        int maxIdx = 0;
        for (int i = 1; i < predictions.length; i++) {
            if (predictions[i] > predictions[maxIdx]) {
                maxIdx = i;
            }
        }
        return maxIdx;
    }


}
