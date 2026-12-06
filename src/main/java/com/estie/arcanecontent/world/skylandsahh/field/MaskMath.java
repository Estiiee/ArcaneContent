package com.estie.arcanecontent.world.skylandsahh.field;

/**
 * Turns a blocky per-quart (4x4 blocks) yes/no mask into a smooth per-block weight in [0,1].
 * The raw mask is blurred with a separable triangle kernel and bilinearly interpolated to block
 * resolution; the 0.5 contour is the (smooth) island region border, and the value itself drives
 * how strongly islands taper away near the border.
 * Pure Java so it can be previewed outside the game.
 */
public final class MaskMath {
    private MaskMath() {}

    public interface RawMask {
        boolean test(int quartX, int quartZ);
    }

    public static double edge(double weight) {
        return Noises.smooth((weight - 0.5) * 2.0);
    }

    /**
     * Weights for the block rectangle [minX, minX+sizeX) x [minZ, minZ+sizeZ), index = (x-minX)*sizeZ + (z-minZ).
     * Returns null if (by a cheap coarse scan) nothing in range is masked.
     */
    public static float[] weights(RawMask raw, int radius, int minX, int minZ, int sizeX, int sizeZ) {
        int nodeMinX = Math.floorDiv(minX - 2, 4);
        int nodeMaxX = Math.floorDiv(minX + sizeX - 3, 4) + 1;
        int nodeMinZ = Math.floorDiv(minZ - 2, 4);
        int nodeMaxZ = Math.floorDiv(minZ + sizeZ - 3, 4) + 1;
        int nx = nodeMaxX - nodeMinX + 1, nz = nodeMaxZ - nodeMinZ + 1;
        int rawMinX = nodeMinX - radius, rawMinZ = nodeMinZ - radius;
        int rx = nx + 2 * radius, rz = nz + 2 * radius;

        // coarse reject on an absolute stride-3 lattice (cache friendly, cheap for non-island chunks)
        boolean any = false;
        outer:
        for (int i = 0; i < rx; i++) {
            int qx = rawMinX + i;
            if (Math.floorMod(qx, 3) != 0) continue;
            for (int k = 0; k < rz; k++) {
                int qz = rawMinZ + k;
                if (Math.floorMod(qz, 3) == 0 && raw.test(qx, qz)) {
                    any = true;
                    break outer;
                }
            }
        }
        if (!any) return null;

        float[][] g = new float[rx][rz];
        for (int i = 0; i < rx; i++) {
            for (int k = 0; k < rz; k++) {
                g[i][k] = raw.test(rawMinX + i, rawMinZ + k) ? 1f : 0f;
            }
        }
        float[][] tmp = new float[nx][rz];
        for (int i = 0; i < nx; i++) {
            for (int k = 0; k < rz; k++) {
                float sum = 0;
                for (int d = -radius; d <= radius; d++) sum += (radius + 1 - Math.abs(d)) * g[i + radius + d][k];
                tmp[i][k] = sum;
            }
        }
        float norm = (float) Math.pow(radius + 1, 4);
        float[][] node = new float[nx][nz];
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < nz; j++) {
                float sum = 0;
                for (int d = -radius; d <= radius; d++) sum += (radius + 1 - Math.abs(d)) * tmp[i][j + radius + d];
                node[i][j] = sum / norm;
            }
        }

        float[] out = new float[sizeX * sizeZ];
        for (int bx = 0; bx < sizeX; bx++) {
            double u = (minX + bx - 2) / 4.0;
            int q0 = (int) Math.floor(u);
            float tx = (float) (u - q0);
            int i0 = q0 - nodeMinX;
            for (int bz = 0; bz < sizeZ; bz++) {
                double v = (minZ + bz - 2) / 4.0;
                int r0 = (int) Math.floor(v);
                float tz = (float) (v - r0);
                int j0 = r0 - nodeMinZ;
                float a = node[i0][j0] * (1 - tx) + node[i0 + 1][j0] * tx;
                float b = node[i0][j0 + 1] * (1 - tx) + node[i0 + 1][j0 + 1] * tx;
                out[bx * sizeZ + bz] = a * (1 - tz) + b * tz;
            }
        }
        return out;
    }
}
