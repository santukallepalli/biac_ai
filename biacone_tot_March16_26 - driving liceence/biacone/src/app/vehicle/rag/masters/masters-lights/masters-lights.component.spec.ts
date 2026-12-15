import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersLightsComponent } from './masters-lights.component';

describe('MastersLightsComponent', () => {
  let component: MastersLightsComponent;
  let fixture: ComponentFixture<MastersLightsComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersLightsComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersLightsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
