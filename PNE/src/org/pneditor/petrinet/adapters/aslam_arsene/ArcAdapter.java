package org.pneditor.petrinet.adapters.aslam_arsene;

import org.pneditor.petrinet.AbstractArc;
import org.pneditor.petrinet.AbstractNode;
import org.pneditor.petrinet.ResetArcMultiplicityException;

import org.pneditor.petrinet.models.aslam_arsene.Arc;

/**
 * Adapte un Arc de notre modèle à l'{@link AbstractArc} attendu par PNE.
 * Régulier = ArcEntrant / ArcSortant, inhibiteur = ArcZero, reset = ArcVideur.
 */
public class ArcAdapter extends AbstractArc {

    /** Type d'arc vu par PNE, fixé par la méthode de PetriNetAdapter qui crée l'arc. */
    enum Type { REGULAR, INHIBITORY, RESET }

    private final Arc arc;
    // Nœuds côté PNE (PlaceAdapter / TransitionAdapter) : notre Arc ne connaît que notre Place et notre Transition
    private final AbstractNode source;
    private final AbstractNode destination;
    private final Type type;

    ArcAdapter(Arc arc, AbstractNode source, AbstractNode destination, Type type) {
        this.arc = arc;
        this.source = source;
        this.destination = destination;
        this.type = type;
    }

    Arc getArc() {
        return arc;
    }

    @Override
    public AbstractNode getSource() {
        return source;
    }

    @Override
    public AbstractNode getDestination() {
        return destination;
    }

    @Override
    public boolean isReset() {
        return type == Type.RESET;
    }

    @Override
    public boolean isRegular() {
        return type == Type.REGULAR;
    }

    @Override
    public boolean isInhibitory() {
        return type == Type.INHIBITORY;
    }

    /**
     * @throws ResetArcMultiplicityException pour un arc reset, qui n'a pas de poids
     */
    @Override
    public int getMultiplicity() throws ResetArcMultiplicityException {
        if (isReset()) {
            throw new ResetArcMultiplicityException();
        }
        return arc.getWeight();
    }

    /**
     * Un poids nul ou négatif est refusé par notre modèle (exigence 6) : il est ignoré
     * pour ne pas faire remonter d'exception dans l'interface de PNE.
     *
     * @throws ResetArcMultiplicityException pour un arc reset, qui n'a pas de poids
     */
    @Override
    public void setMultiplicity(int multiplicity) throws ResetArcMultiplicityException {
        if (isReset()) {
            throw new ResetArcMultiplicityException();
        }
        if (multiplicity > 0) {
            arc.setWeight(multiplicity);
        }
    }
}
