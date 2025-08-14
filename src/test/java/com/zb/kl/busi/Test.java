package com.zb.kl.busi;

import com.zb.kl.event.EventProcessor;

public class Test {

    public static void main(String[] args) {
        EventProcessor eventProcessor = new EventProcessor();
        System.out.println(System.identityHashCode(eventProcessor));

        EventProcessor eventProcessor2 = new EventProcessor();
        System.out.println(System.identityHashCode(eventProcessor2));
    }

}
