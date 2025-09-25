import tensorflow as tf
import tensorflow_hub as hub

model = tf.keras.applications.MobileNetV2(weights="imagenet")
tf.saved_model.save(model, "mobilenetv2_saved_model")