import React from 'react';
import '../App.css';
import '../static/css/home/home.css';

export default function Home(){
    return(
        <div className="home-page-container">
            <div className="hero-div">
                <h1 className="home-title">Welcome to Pocket Imperium</h1>
                
                <p className="home-description">
                    Pocket Imperium is a compact strategy game where three players compete for control, 
                    manage resources, and outscore their opponents through planning and timing.
                </p>
                
                <p className="home-hint">
                    Head to Games to start playing.
                </p>
            </div>
        </div>
    );
}
