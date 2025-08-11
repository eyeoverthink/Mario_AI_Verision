#type vertex
#version 330 core
layout (location=0) in vec3 aPos;
layout (location=1) in vec4 aColor;

out vec4 fColor;

uniform vec2 uPositionOffset;

void main()
{
    fColor = aColor;
    gl_Position = vec4(aPos.xy + uPositionOffset, aPos.z, 1.0);
}

#type fragment
#version 330 core
out vec4 FragColor;

in vec4 fColor;

void main()
{
    FragColor = fColor;
}
