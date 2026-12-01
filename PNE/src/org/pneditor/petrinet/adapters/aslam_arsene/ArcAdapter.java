package org.pneditor.petrinet.adapters.aslam_arsene;

import org.pneditor.petrinet.AbstractArc;
import org.pneditor.petrinet.AbstractNode;
import org.pneditor.petrinet.ResetArcMultiplicityException;

import petri.Arc;
import petri.ArcVideur;
import petri.ArcZero;

/**
 * Adapte un arc de notre modèle à l'{@link AbstractArc} attendu par PNE.
 */
public class ArcAdapter extends AbstractArc {

    private final Arc arc;
    private final AbstractNode source;
    private final AbstractNode destination;

    ArcAdapter(Arc arc, AbstractNode source, AbstractNode destination) {
        this.arc = arc;
        this.source = source;
        this.destination = destination;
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
        return arc instanceof ArcVideur;
    }

    @Override
    public boolean isRegular() {
        return !isReset() && !isInhibitory();
    }

    @Override
    public boolean isInhibitory() {
        return arc instanceof ArcZero;
    }

    @Override
    public int getMultiplicity() throws ResetArcMultiplicityException {
        if (isReset()) {
            throw new ResetArcMultiplicityException();
        }
        return arc.getWeight();
    }

    @Override
    public void setMultiplicity(int multiplicity) throws ResetArcMultiplicityException {
        if (isReset()) {
            throw new ResetArcMultiplicityException();
        }
        // Le seuil d'un ArcZero est fixé par le modèle.
        if (!isInhibitory()) {
            arc.setWeight(multiplicity);
        }
    }
}
