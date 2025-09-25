 Compiler DJL manuellement et utiliser mavenLocal()
Clone DJL depuis GitHub :

> git clone https://github.com/deepjavalibrary/djl.git
> cd djl
> ./gradlew build publishToMavenLocal -x test


groovy :
repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    implementation 'ai.djl.huggingface:hub:0.33.0'
}

//////////////////

download stable diffusion :

- pip install diffusers transformers safetensors accelerate
- run script python in folder "/py"
 > python import.py
