package kaptainwutax.seedcrackerX.render;

import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.LineRenderPipelineVariant;
import net.minecraft.client.renderer.rendertype.LayeringTransform;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

public final class NoDepthLayer {
    private NoDepthLayer() {
    }

    private static final LineRenderPipelineVariant NO_DEPTH = new LineRenderPipelineVariant(
        "seedcrackerx_no_depth", ColorTargetState.DEFAULT,
        new DepthStencilState(CompareOp.ALWAYS_PASS, false), true
    );

    public static final RenderType LINES_NO_DEPTH_LAYER = RenderType.create("seedcrackerx_no_depth",
        RenderSetup.nonOitBuilder(RenderPipelines.lines(new RenderPipelines.LinesParameters(NO_DEPTH, null)))
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup()
    );
}
