package team.lodestar.enchmod.client.model;

import team.lodestar.enchmod.EnchMod;
import team.lodestar.enchmod.common.menu.NewEnchantingTableMenu;
import team.lodestar.lodestone.systems.model.geo.BedrockGeometryModel;
import team.lodestar.lodestone.systems.model.geo.data.GeoBone;

public class BookModel extends BedrockGeometryModel {
    private GeoBone[] pages = new GeoBone[NewEnchantingTableMenu.PAGE_COUNT];

    public BookModel() {
        super(EnchMod.path("models/book3.geo.json"));
    }

    @Override
    public void loadModel() {
        super.loadModel();

        GeoBone root = this.root;
        var bindyBit = root.getChild("bindy_bit");
        var pages = bindyBit.getChild("pages");
        var originalPage = pages.getChild("page");
        pages.getChildren().remove("page");
        pages.addChild("page_0", originalPage);
        this.pages[0] = originalPage;

        for (int i = 1; i < this.pages.length; i++) {
            var pageCopy = originalPage.copy();
            pages.addChild("page_" + i, pageCopy);
            this.pages[i] = pageCopy;
        }
    }

    public GeoBone[] getPages() {
        return this.pages;
    }
}
