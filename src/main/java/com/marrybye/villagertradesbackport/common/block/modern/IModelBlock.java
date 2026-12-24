package com.marrybye.villagertradesbackport.common.block.modern;

/** A block that is drawn from a model file of 26.4. */
public interface IModelBlock {

    /** Name of the file in assets/villagertradesbackport/models/block. */
    String getModel(int meta);

    /** Clockwise quarter turns of the model, as in the blockstate files. */
    int getModelRotation(int meta);
}
