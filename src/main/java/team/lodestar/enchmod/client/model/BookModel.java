package team.lodestar.enchmod.client.model;

import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.client.renderer.BookPageContentPart;
import team.lodestar.enchmod.client.renderer.BookPageDecal;
import team.lodestar.enchmod.common.enchanting.EnchantmentBrick;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.lodestone.systems.model.geo.BedrockGeometryModel;
import team.lodestar.lodestone.systems.model.geo.data.GeoBone;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookModel extends BedrockGeometryModel {
    private final GeoBone[] pages = new GeoBone[NewEnchantingTableMenu.PAGE_COUNT];
    private final List<Optional<EnchantmentBrick>> currentSpreadBricks = new ArrayList<>();
    private final List<Optional<EnchantmentBrick>> targetSpreadBricks = new ArrayList<>();
    private final List<List<BookPageDecal>> pageDecals = new ArrayList<>();

    private int currentSpread = 1;
    private int targetSpread = 1;

    public BookModel() {
        super(EnchMod.path("models/book3.geo.json"));
    }

    @Override
    public void loadModel() {
        super.loadModel();

        GeoBone root = this.root;
        GeoBone bindyBit = root.getChild("bindy_bit");
        GeoBone pages = bindyBit.getChild("pages");
        GeoBone originalPage = pages.getChild("page");
        pages.getChildren().remove("page");
        pages.addChild("page_0", originalPage);
        this.pages[0] = originalPage;

        for (int i = 1; i < this.pages.length; i++) {
            GeoBone pageCopy = originalPage.copy();
            pages.addChild("page_" + i, pageCopy);
            this.pages[i] = pageCopy;
        }

        for (int i = 0; i < this.pages.length; i++) {
            int pageIndex = i;
            this.pages[i].addCustomPart(new BookPageContentPart(() -> getBricksForPageSide(pageIndex, true), () -> getDecalsForPage(pageIndex), 0, true, true, 1, 3));
            this.pages[i].addCustomPart(new BookPageContentPart(() -> getBricksForPageSide(pageIndex, false), () -> getDecalsForPage(pageIndex), 9, false, false, 1, 3));
        }
    }

    public void setPageContent(List<Optional<EnchantmentBrick>> currentBricks, List<Optional<EnchantmentBrick>> targetBricks, List<List<BookPageDecal>> decals, int currentSpread, int targetSpread) {
        this.currentSpreadBricks.clear();
        this.targetSpreadBricks.clear();
        this.pageDecals.clear();

        if (currentBricks != null) {
            this.currentSpreadBricks.addAll(currentBricks);
        }
        if (targetBricks != null) {
            this.targetSpreadBricks.addAll(targetBricks);
        }
        if (decals != null) {
            this.pageDecals.addAll(decals);
        }

        int maxSpread = Math.max(1, this.pages.length - 1);
        this.currentSpread = Math.clamp(currentSpread, 1, maxSpread);
        this.targetSpread = Math.clamp(targetSpread, 1, maxSpread);
    }

    private List<Optional<EnchantmentBrick>> getBricksForPageSide(int pageIndex, boolean leftSide) {
        int sideSpread = leftSide ? pageIndex + 1 : pageIndex;

        if (sideSpread == targetSpread) {
            return targetSpreadBricks;
        }
        if (sideSpread == currentSpread) {
            return currentSpreadBricks;
        }

        return List.of();
    }

    private List<BookPageDecal> getDecalsForPage(int pageIndex) {
        if (pageIndex >= 0 && pageIndex < pageDecals.size()) {
            return pageDecals.get(pageIndex);
        }

        return List.of();
    }

    public GeoBone[] getPages() {
        return this.pages;
    }
}