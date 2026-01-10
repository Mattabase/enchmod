package team.lodestar.enchmod.client.model;

import team.lodestar.enchmod.EnchMod;
import team.lodestar.lodestone.systems.model.geo.BedrockGeometryModel;
import team.lodestar.lodestone.systems.model.geo.data.GeoBone;

public class BookModel extends BedrockGeometryModel {
    private GeoBone[] pages = new GeoBone[20];

    public BookModel() {
        super(EnchMod.path("models/book3.geo.json"));
    }

    @Override
    public void loadModel() {
        super.loadModel();

        GeoBone root = this.root;
        var bindyBit = root.getChild("bindy_bit");
        var pages = bindyBit.getChild("pages");
        var page = pages.getChild("page");
        page.setHidden(true);

        for (int i = 0; i < this.pages.length; i++) {
            var pageCopy = page.copy();
            pages.addChild("page_" + i, pageCopy);
            this.pages[i] = pageCopy;
        }
    }

    public GeoBone[] getPages() {
        return this.pages;
    }
}
