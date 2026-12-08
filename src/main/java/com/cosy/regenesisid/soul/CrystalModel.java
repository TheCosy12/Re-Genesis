package com.cosy.regenesisid.soul;

import com.cosy.regenesisid.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Własny, prosty wczytywacz modelu .obj (trójkąty i wielokąty, UV, normalne).
 * Model jest skalowany tak, żeby miał dokładnie TARGET_HEIGHT kratek wysokości, ustawiany na środku bloku
 * i "wyrasta z ziemi" (najniższy punkt na wysokości 0).
 */
public class CrystalModel {

    private static final ResourceLocation MODEL =
            new ResourceLocation(Reference.MODID, "models/crystal/crystal_of_redemption.obj");
    private static final double TARGET_HEIGHT = 2.0D; // wysokość kryształu w kratkach

    private static float[] data;        // dla każdego wierzchołka: x, y, z, u, v, nx, ny, nz
    private static int vertexCount;
    private static boolean loadFailed;

    public static void render() {
        if (data == null && !loadFailed) {
            load();
        }
        if (data == null) {
            return;
        }
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.getBuffer();
        buffer.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX_NORMAL);
        for (int i = 0; i < vertexCount; i++) {
            int o = i * 8;
            buffer.pos(data[o], data[o + 1], data[o + 2]).tex(data[o + 3], data[o + 4])
                    .normal(data[o + 5], data[o + 6], data[o + 7]).endVertex();
        }
        tessellator.draw();
    }

    private static void load() {
        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        List<int[][]> faces = new ArrayList<>(); // każda ściana: lista {v, vt, vn}

        try (IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(MODEL);
             BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] p = line.trim().split("\\s+");
                if (p.length < 2) {
                    continue;
                }
                switch (p[0]) {
                    case "v":
                        positions.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                        break;
                    case "vt":
                        uvs.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2])});
                        break;
                    case "vn":
                        normals.add(new float[]{Float.parseFloat(p[1]), Float.parseFloat(p[2]), Float.parseFloat(p[3])});
                        break;
                    case "f":
                        int[][] face = new int[p.length - 1][3];
                        for (int i = 1; i < p.length; i++) {
                            String[] idx = p[i].split("/", -1);
                            face[i - 1][0] = resolve(idx[0], positions.size());
                            face[i - 1][1] = idx.length > 1 && !idx[1].isEmpty() ? resolve(idx[1], uvs.size()) : -1;
                            face[i - 1][2] = idx.length > 2 && !idx[2].isEmpty() ? resolve(idx[2], normals.size()) : -1;
                        }
                        faces.add(face);
                        break;
                    default:
                        break;
                }
            }
        } catch (Exception e) {
            System.err.println("[ReGenesis] Nie udało się wczytać modelu kryształu: " + e);
            loadFailed = true;
            return;
        }
        if (positions.isEmpty() || faces.isEmpty()) {
            loadFailed = true;
            return;
        }

        // Wymiary modelu, żeby przeskalować go do 2 kratek wysokości i wyśrodkować
        float minX = Float.MAX_VALUE, maxX = -Float.MAX_VALUE;
        float minY = Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE, maxZ = -Float.MAX_VALUE;
        for (float[] v : positions) {
            minX = Math.min(minX, v[0]); maxX = Math.max(maxX, v[0]);
            minY = Math.min(minY, v[1]); maxY = Math.max(maxY, v[1]);
            minZ = Math.min(minZ, v[2]); maxZ = Math.max(maxZ, v[2]);
        }
        double height = Math.max(1.0E-6, maxY - minY);
        double scale = TARGET_HEIGHT / height;
        double centerX = (minX + maxX) / 2.0;
        double centerZ = (minZ + maxZ) / 2.0;

        List<Float> out = new ArrayList<>();
        for (int[][] face : faces) {
            // triangulacja wachlarzem: (0, k, k+1)
            for (int k = 1; k < face.length - 1; k++) {
                int[][] tri = {face[0], face[k], face[k + 1]};
                float[] faceNormal = computeNormal(positions, tri);
                for (int[] corner : tri) {
                    float[] pos = positions.get(corner[0]);
                    out.add((float) ((pos[0] - centerX) * scale + 0.5D));
                    out.add((float) ((pos[1] - minY) * scale));
                    out.add((float) ((pos[2] - centerZ) * scale + 0.5D));
                    if (corner[1] >= 0 && corner[1] < uvs.size()) {
                        out.add(uvs.get(corner[1])[0]);
                        out.add(1.0F - uvs.get(corner[1])[1]); // w OBJ oś V jest odwrócona względem Minecrafta
                    } else {
                        out.add(0.0F);
                        out.add(0.0F);
                    }
                    float[] n = corner[2] >= 0 && corner[2] < normals.size() ? normals.get(corner[2]) : faceNormal;
                    out.add(n[0]);
                    out.add(n[1]);
                    out.add(n[2]);
                }
            }
        }
        float[] array = new float[out.size()];
        for (int i = 0; i < array.length; i++) {
            array[i] = out.get(i);
        }
        vertexCount = array.length / 8;
        data = array;
    }

    // Indeksy w OBJ liczą się od 1, ujemne liczą się od końca
    private static int resolve(String token, int size) {
        int index = Integer.parseInt(token);
        return index > 0 ? index - 1 : size + index;
    }

    private static float[] computeNormal(List<float[]> positions, int[][] tri) {
        float[] a = positions.get(tri[0][0]);
        float[] b = positions.get(tri[1][0]);
        float[] c = positions.get(tri[2][0]);
        float ux = b[0] - a[0], uy = b[1] - a[1], uz = b[2] - a[2];
        float vx = c[0] - a[0], vy = c[1] - a[1], vz = c[2] - a[2];
        float nx = uy * vz - uz * vy;
        float ny = uz * vx - ux * vz;
        float nz = ux * vy - uy * vx;
        float length = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        return length == 0 ? new float[]{0, 1, 0} : new float[]{nx / length, ny / length, nz / length};
    }
}
