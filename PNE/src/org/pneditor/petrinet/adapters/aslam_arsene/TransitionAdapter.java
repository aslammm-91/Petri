package org.pneditor.petrinet.adapters.aslam_arsene;

import org.pneditor.petrinet.AbstractTransition;

import org.pneditor.petrinet.models.aslam_arsene.Transition;

/**
 * Adapte une Transition de notre modèle à l'{@link AbstractTransition} attendue par PNE.
 * Le libellé affiché est géré par PNE ; la franchissabilité et le tir passent par {@link PetriNetAdapter}.
 */
public class TransitionAdapter extends AbstractTransition {

    private final Transition transition;

    public TransitionAdapter(Transition transition) {
        super(transition.getName());
        this.transition = transition;
    }

    // Visibilité paquet : seul PetriNetAdapter a besoin de retrouver la transition de notre modèle
    Transition getTransition() {
        return transition;
    }
}
