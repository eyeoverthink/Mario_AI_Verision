package com.fraymus.scenes;

import com.fraymus.input.KeyListener;
import com.fraymus.renderer.Shader;
import org.joml.Vector2f;

import static org.lwjgl.glfw.GLFW.*;

import static org.lwjgl.opengl.GL30.*;

public class LevelEditorScene extends Scene {

    private int vertexArray, vertexBuffer, elementBuffer;
    private Shader defaultShader;
    private Vector2f squarePosition;
    private float squareSpeed = 0.5f;

    private float[] vertexArrayData = {
        // position              // color
         0.5f, -0.5f, 0.0f,       1.0f, 0.0f, 0.0f, 1.0f, // Bottom right
        -0.5f,  0.5f, 0.0f,       0.0f, 1.0f, 0.0f, 1.0f, // Top left
         0.5f,  0.5f, 0.0f,       0.0f, 0.0f, 1.0f, 1.0f, // Top right
        -0.5f, -0.5f, 0.0f,       1.0f, 1.0f, 0.0f, 1.0f, // Bottom left
    };

    // IMPORTANT: Must be in counter-clockwise order
    private int[] elementArray = {
            /*
                   x(1)     x(2)


                x(0)    x(3)
            */
            2, 1, 0, // Top right triangle
            0, 1, 3  // Bottom left triangle
    };

    public LevelEditorScene() {
        this.squarePosition = new Vector2f();
    }

    @Override
    public void init() {
        defaultShader = new Shader("src/main/resources/shaders/default.glsl");
        defaultShader.compile();

        // ============================================================
        // Generate VAO, VBO, and EBO buffer objects, and send to GPU
        // ============================================================
        vertexArray = glGenVertexArrays();
        glBindVertexArray(vertexArray);

        // Create a float buffer of vertices
        vertexBuffer = glGenBuffers();
        glBindBuffer(GL_ARRAY_BUFFER, vertexBuffer);
        glBufferData(GL_ARRAY_BUFFER, vertexArrayData, GL_STATIC_DRAW);

        // Create the indices and upload
        elementBuffer = glGenBuffers();
        glBindBuffer(GL_ELEMENT_ARRAY_BUFFER, elementBuffer);
        glBufferData(GL_ELEMENT_ARRAY_BUFFER, elementArray, GL_STATIC_DRAW);

        // Add the vertex attribute pointers
        int positionsSize = 3;
        int colorSize = 4;
        int floatSizeBytes = 4;
        int vertexSizeBytes = (positionsSize + colorSize) * floatSizeBytes;
        glVertexAttribPointer(0, positionsSize, GL_FLOAT, false, vertexSizeBytes, 0);
        glEnableVertexAttribArray(0);

        glVertexAttribPointer(1, colorSize, GL_FLOAT, false, vertexSizeBytes, positionsSize * floatSizeBytes);
        glEnableVertexAttribArray(1);
    }

    @Override
    public void update(float dt) {
        // Update square position based on keyboard input
        if (KeyListener.isKeyPressed(GLFW_KEY_UP)) {
            squarePosition.y += squareSpeed * dt;
        }
        if (KeyListener.isKeyPressed(GLFW_KEY_DOWN)) {
            squarePosition.y -= squareSpeed * dt;
        }
        if (KeyListener.isKeyPressed(GLFW_KEY_LEFT)) {
            squarePosition.x -= squareSpeed * dt;
        }
        if (KeyListener.isKeyPressed(GLFW_KEY_RIGHT)) {
            squarePosition.x += squareSpeed * dt;
        }

        defaultShader.use();
        defaultShader.uploadVec2f("uPositionOffset", squarePosition);

        // Bind the VAO that we're using
        glBindVertexArray(vertexArray);

        // Enable the vertex attribute pointers
        glEnableVertexAttribArray(0);
        glEnableVertexAttribArray(1);

        glDrawElements(GL_TRIANGLES, elementArray.length, GL_UNSIGNED_INT, 0);

        // Unbind everything
        glDisableVertexAttribArray(0);
        glDisableVertexAttribArray(1);
        glBindVertexArray(0);

        defaultShader.detach();
    }
}
