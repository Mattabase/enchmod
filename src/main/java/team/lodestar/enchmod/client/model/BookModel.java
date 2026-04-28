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
    private final List<Optional<EnchantmentBrick>> pageBricks = new ArrayList<>();
    private final List<BookPageDecal> pageDecals = new ArrayList<>();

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

        for (GeoBone page : this.pages) {
            page.addCustomPart(new BookPageContentPart(() -> this.pageBricks, () -> this.pageDecals, 0, true, true, -1, 1));
            page.addCustomPart(new BookPageContentPart(() -> this.pageBricks, () -> this.pageDecals, 9, false, false, 0, 1));
        }
    }

    public void setPageContent(List<Optional<EnchantmentBrick>> glyphs, List<BookPageDecal> decals) {
        this.pageBricks.clear();
        this.pageDecals.clear();

        if (glyphs != null) {
            this.pageBricks.addAll(glyphs);
        }

        if (decals != null) {
            this.pageDecals.addAll(decals);
        }
    }

    public GeoBone[] getPages() {
        return this.pages;
    }
}