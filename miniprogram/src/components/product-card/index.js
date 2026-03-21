"use strict";
Component({
    properties: {
        product: {
            type: Object,
            value: {},
        },
    },
    methods: {
        handleTap() {
            this.triggerEvent("tapcard", {
                product: this.properties.product,
            });
        },
    },
});
