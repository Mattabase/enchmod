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
    public static final int SLOTS_PER_FACE = 9;
    private final GeoBone[] pages = new GeoBone[NewEnchantingTableMenu.PAGE_COUNT];
    private final List<List<Optional<EnchantmentBrick>>> leftFaceBricks = new ArrayList<>();
    private final List<List<Optional<EnchantmentBrick>>> rightFaceBricks = new ArrayList<>();
    private final List<List<BookPageDecal>> leftFaceDecals = new ArrayList<>();
    private final List<List<BookPageDecal>> rightFaceDecals = new ArrayList<>();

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
            leftFaceBricks.add(emptyFace());
            rightFaceBricks.add(emptyFace());
            leftFaceDecals.add(List.of());
            rightFaceDecals.add(List.of());
        }

        for (int i = 0; i < this.pages.length; i++) {
            int leaf = i;
            this.pages[i].addCustomPart(new BookPageContentPart(() -> leftFaceBricks.get(leaf), () -> leftFaceDecals.get(leaf), 0, true, true, 1, 3));
            this.pages[i].addCustomPart(new BookPageContentPart(() -> rightFaceBricks.get(leaf), () -> rightFaceDecals.get(leaf), 0, false, false, 1, 3));
        }
    }

    private static List<Optional<EnchantmentBrick>> emptyFace() {
        List<Optional<EnchantmentBrick>> face = new ArrayList<>(SLOTS_PER_FACE);
        for (int i = 0; i < SLOTS_PER_FACE; i++) {
            face.add(Optional.empty());
        }
        return face;
    }

    private boolean validLeaf(int leaf) {
        return leaf >= 0 && leaf < pages.length;
    }

    public void setLeftFaceBricks(int leaf, List<Optional<EnchantmentBrick>> bricks) {
        if (!validLeaf(leaf)) return;
        leftFaceBricks.set(leaf, copyFace(bricks));
    }

    public void setRightFaceBricks(int leaf, List<Optional<EnchantmentBrick>> bricks) {
        if (!validLeaf(leaf)) return;
        rightFaceBricks.set(leaf, copyFace(bricks));
    }

    public void setLeftFaceDecals(int leaf, List<BookPageDecal> decals) {
        if (!validLeaf(leaf)) return;
        leftFaceDecals.set(leaf, decals == null ? List.of() : new ArrayList<>(decals));
    }

    public void setRightFaceDecals(int leaf, List<BookPageDecal> decals) {
        if (!validLeaf(leaf)) return;
        rightFaceDecals.set(leaf, decals == null ? List.of() : new ArrayList<>(decals));
    }

    private static List<Optional<EnchantmentBrick>> copyFace(List<Optional<EnchantmentBrick>> source) {
        List<Optional<EnchantmentBrick>> face = new ArrayList<>(SLOTS_PER_FACE);
        for (int i = 0; i < SLOTS_PER_FACE; i++) {
            if (source != null && i < source.size() && source.get(i) != null) {
                face.add(source.get(i));
            } else {
                face.add(Optional.empty());
            }
        }
        return face;
    }

    public GeoBone[] getPages() {
        return this.pages;
    }
}