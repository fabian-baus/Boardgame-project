import React from "react";
import { BsDot, BsFillRocketTakeoffFill } from "react-icons/bs";
import { FaCheck, FaPaperPlane, FaTimes } from "react-icons/fa";
import { ImAirplane } from "react-icons/im";
import "../../static/css/pricing/pricingPage.css";
import {COLORS} from "../../static/StaticResources";

export default function PlanList() {
    return (
        // Apply the background and border styles to the main container
        <div
            className="pricing-page-container"
            style={{
                backgroundColor: COLORS.appBackground,
                minHeight: '100vh',
                padding: '3rem 1rem',
                color: 'white'
            }}
        >
            <div>
                <h1 className="pricing-title" style={{ 
                    color: COLORS.emerald,
                    fontFamily: 'var(--font-heading)',
                    textTransform: 'uppercase',
                    letterSpacing: '0.05em'
                }}>Pricing Plans</h1>
            </div>
            <div className="section-pricing">
                <div className="pricing-container">

                    {/* CARD 1: BASIC */}
                    <div className="pricing-card text-center">
                        <div className="title">
                            <div className="icon">
                                <FaPaperPlane color="white" />
                            </div>
                            <h2>BASIC</h2>
                        </div>
                        <div className="plan-price">
                            <h4>FREE</h4>
                        </div>
                        <div className="option">
                            <ul>
                                <li>
                                    <BsDot color="white" /> 2 Games per week
                                </li>
                            </ul>
                        </div>
                    </div>
                    {/* END Col one */}

                    {/* CARD 2: GOLD */}
                    <div className="pricing-card text-center">
                        <div className="title">
                            <div className="icon">
                                <ImAirplane color="white" />
                            </div>
                            <h2>GOLD</h2>
                        </div>
                        <div className="plan-price">
                            <h4>5</h4>

                            <h5>€</h5>
                        </div>
                        <div className="option">
                            <ul>
                                <li>
                                    <BsDot color="white" /> 4 games per week
                                </li>
                                <li>
                                    <FaCheck color="green" /> Statistics page
                                </li>
                            </ul>
                        </div>
                    </div>
                    {/* END Col two */}

                    {/* CARD 3: PLATINUM */}
                    <div className="pricing-card text-center">
                        <div className="title" style={{display: "flex", flexDirection: "column", alignItems: "center"}}>
                            <div className="icon">
                                <BsFillRocketTakeoffFill color="white" />
                            </div>
                            <h2>PLATINUM</h2>
                        </div>
                        <div className="plan-price">
                            <h4>12</h4>

                            <h5>€</h5>
                        </div>
                        <div className="option">
                            <ul>
                                <li>
                                    <BsDot color="white" /> 7 games per week
                                </li>
                                <li>
                                    <FaCheck color="green" /> Advanced Statistics page
                                </li>
                                <li>
                                    <FaCheck color="green" /> Social gaming for your games
                                </li>
                                <li>
                                    <FaCheck color="green" /> Social gaming for your games
                                </li>
                            </ul>
                        </div>
                    </div>
                    {/* END Col three */}
                </div>
            </div>
        </div>
    );
}
