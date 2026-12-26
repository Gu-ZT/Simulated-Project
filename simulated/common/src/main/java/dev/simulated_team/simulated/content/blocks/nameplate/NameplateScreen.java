package dev.simulated_team.simulated.content.blocks.nameplate;

import com.mojang.blaze3d.platform.InputConstants;
import dev.simulated_team.simulated.Simulated;
import dev.simulated_team.simulated.data.SimLang;
import dev.simulated_team.simulated.network.packets.name_plate.NameplateChangeNamePacket;
import dev.simulated_team.simulated.network.SimPacketManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3x2fStack;

public class NameplateScreen extends Screen {
   public static final int MAX_WIDTH = 8 * 16 - 6;
   private final NameplateBlockEntity be;
   private String message;
   private int frame;
   private int cursorPos;

   private Button button;

   public NameplateScreen(final NameplateBlockEntity pSign) {
      this(pSign, SimLang.translate("nameplate.edit").component());
   }

   public NameplateScreen(final NameplateBlockEntity pSign, final Component pTitle) {
      super(pTitle);
      this.be = pSign;
      this.message = pSign.getName() != null ? pSign.getName() : "";
      this.cursorPos = this.message.length();
   }

   @Override
   protected void init() {
      this.button = this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE,
              (button) -> this.onDone()).bounds(this.width / 2 - 100,
              this.height / 4 + 144,
              200,
              20).build());
   }

   @Override
   public void tick() {
      ++this.frame;
      if (!this.isValid()) {
         this.onDone();
      }
   }

   private boolean isValid() {
      return this.minecraft != null &&
              this.minecraft.player != null &&
              !this.be.isRemoved() &&
              NameplateBlockEntity.canPlayerReach(this.be, this.minecraft.player);
   }

   @Override
   public boolean keyPressed(final KeyEvent event) {
      final int key = event.key();
      if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
         this.onDone();
         return true;
      }
      if (key == InputConstants.KEY_BACKSPACE) {
         if (this.cursorPos > 0 && !this.message.isEmpty()) {
            this.message = this.message.substring(0, this.cursorPos - 1) + this.message.substring(this.cursorPos);
            this.cursorPos--;
         }
         return true;
      }
      if (key == InputConstants.KEY_DELETE) {
         if (this.cursorPos < this.message.length()) {
            this.message = this.message.substring(0, this.cursorPos) + this.message.substring(this.cursorPos + 1);
         }
         return true;
      }
      if (key == InputConstants.KEY_LEFT) {
         this.cursorPos = Math.max(0, this.cursorPos - 1);
         return true;
      }
      if (key == InputConstants.KEY_RIGHT) {
         this.cursorPos = Math.min(this.message.length(), this.cursorPos + 1);
         return true;
      }
      if (key == InputConstants.KEY_HOME) {
         this.cursorPos = 0;
         return true;
      }
      if (key == InputConstants.KEY_END) {
         this.cursorPos = this.message.length();
         return true;
      }
      return super.keyPressed(event);
   }

   @Override
   public boolean charTyped(final CharacterEvent event) {
      if (event.isAllowedChatCharacter()) {
         final String inserted = event.codepointAsString();
         final String next = this.message.substring(0, this.cursorPos) + inserted + this.message.substring(this.cursorPos);
         if (this.font.width(next) <= MAX_WIDTH) {
            this.message = next;
            this.cursorPos += inserted.length();
         }
         return true;
      }
      return false;
   }

   @Override
   public void extractRenderState(final GuiGraphicsExtractor gui) {
      this.extractBackground(gui);
      gui.centeredText(this.font, this.title, this.width / 2, 40, 0xFFFFFFFF);
      this.renderSign(gui);
      super.extractRenderState(gui);
   }

   @Override
   public void onClose() {
      this.onDone();
   }

   @Override
   public void removed() {
      SimPacketManager.server().sendPacket(new NameplateChangeNamePacket(this.be.findController().getBlockPos(), this.message));
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   protected void renderSignBackground(final GuiGraphicsExtractor gui, final BlockState pState) {
      final String color = ((NameplateBlock) pState.getBlock()).getColor().getSerializedName();

      final Matrix3x2fStack ps = gui.pose();

      ps.pushMatrix();
      final float sy = 15.0f / 12.0f;
      ps.scale(sy, sy);
      ps.translate(8.0f - 16.0f * 4, 5.7f);

      gui.blit(GuiPipeline.TEXTURED, Simulated.path("textures/block/nameplate/" + color + "_nameplate.png"), -8, -8, 0.0F, 12.0F, 16, 10, 32, 32);

      for (int i = 0; i < 6; i++) {
         ps.translate(16.0f, 0.0f);
         gui.blit(GuiPipeline.TEXTURED, Simulated.path("textures/block/nameplate/" + color + "_nameplate.png"), -8, -8, 8.0F, 12.0F, 16, 10, 32, 32);
      }
      ps.translate(16.0f, 0.0f);
      gui.blit(GuiPipeline.TEXTURED, Simulated.path("textures/block/nameplate/" + color + "_nameplate.png"), -8, -8, 16.0F, 12.0F, 16, 10, 32, 32);

      ps.popMatrix();
   }

   protected void offsetSign(final GuiGraphicsExtractor pGuiGraphics, final BlockState pState) {
      pGuiGraphics.pose().translate((float) this.width / 2.0F, this.height / 2f - 26);
   }

   private void renderSign(final GuiGraphicsExtractor pGuiGraphics) {
      final Matrix3x2fStack ps = pGuiGraphics.pose();

      ps.pushMatrix();
      final BlockState blockstate = this.be.getBlockState();
      this.offsetSign(pGuiGraphics, blockstate);
      final float scale = 2.0f;
      ps.scale(scale, scale);
      ps.pushMatrix();
      this.renderSignBackground(pGuiGraphics, blockstate);
      ps.popMatrix();
      this.renderSignText(pGuiGraphics);
      ps.popMatrix();
   }

   private void renderSignText(final GuiGraphicsExtractor pGuiGraphics) {
      final int lineHeight = 8;
      final int color = 0xFF000000 | this.be.getDarkColor(this.be.getTextColor());

      final boolean cursorFlash = this.frame / 6 % 2 == 0;
      final int pos = Math.clamp(this.cursorPos, 0, this.message.length());

      if (this.message != null) {
         final String shaped = this.font.isBidirectional() ? this.font.bidirectionalShaping(this.message) : this.message;
         final int w = -this.font.width(shaped) / 2;
         pGuiGraphics.text(this.font, shaped, w, 0, color, false);
         if (cursorFlash) {
            final int l1 = this.font.width(shaped.substring(0, Math.min(pos, shaped.length())));
            final int i2 = l1 - this.font.width(shaped) / 2;
            if (pos >= shaped.length()) {
               pGuiGraphics.text(this.font, "_", i2, 0, color, false);
            } else {
               pGuiGraphics.fill(i2, -1, i2 + 1, lineHeight, color);
            }
         }
      }
   }

   private void onDone() {
      this.minecraft.gui.setScreen(null);
   }

   public static void setScreen(final NameplateBlockEntity be) {
      if (be != null && NameplateBlockEntity.canPlayerReach(be, Minecraft.getInstance().player)) {
         final NameplateScreen screen = new NameplateScreen(be.findController());
         Minecraft.getInstance().gui.setScreen(screen);
      }
   }
}