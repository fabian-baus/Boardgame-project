import React from 'react';
import '../App.css';
import '../static/css/home/home.css';
import logo from '../static/images/US-marca-digital_0.png';

export default function Home(){
    return(
        <div className="home-page-container">
            <div className="hero-div">
                <h1>Your game</h1>
                <h3>---</h3>
                <h3>Do you want to play?</h3>
                <img src={logo} alt="US-Logo" className="game Logo"/>
            </div>
        </div>
    );
}